package com.duytranth28_38.ShopApp.service.impl;

import com.duytranth28_38.ShopApp.dto.request.user.UpdateProfileRequest;
import com.duytranth28_38.ShopApp.dto.request.user.UserCreationRequest;
import com.duytranth28_38.ShopApp.dto.request.user.UserUpdatedRequest;
import com.duytranth28_38.ShopApp.dto.response.user.UserCreationResponse;
import com.duytranth28_38.ShopApp.dto.response.user.UserResponse;
import com.duytranth28_38.ShopApp.dto.response.user.UserResponseReview;
import com.duytranth28_38.ShopApp.dto.response.user.UserUpdatedResponse;
import com.duytranth28_38.ShopApp.entity.UserEntity;
import com.duytranth28_38.ShopApp.enums.OwnerType;
import com.duytranth28_38.ShopApp.exception.AppException;
import com.duytranth28_38.ShopApp.exception.ErrorCode;
import com.duytranth28_38.ShopApp.mapper.UserMapper;
import com.duytranth28_38.ShopApp.repository.RoleRepository;
import com.duytranth28_38.ShopApp.repository.UserRepository;
import com.duytranth28_38.ShopApp.service.interfaces.IUserService;
import com.duytranth28_38.ShopApp.utils.DeleteImgUrlUtil;
import com.duytranth28_38.ShopApp.utils.FileParamUtil;
import com.duytranth28_38.ShopApp.utils.JwtUtil;
import com.github.javafaker.Faker;
import com.nimbusds.jose.JOSEException;
import event.dto.NotificationEvent;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.sql.Date;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE,makeFinal = true)
public class UserServiceImpl implements IUserService {
    UserRepository userRepository;
    UserMapper userMapper;
    RoleRepository roleRepository;

    KafkaTemplate<String, Object> kafkaTemplate;

    JwtUtil jwtUtil;
    DeleteImgUrlUtil deleteImgUrlUtil;
    FileManagementServiceImpl fileManagementService;

    PasswordEncoder passwordEncoder;

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public UserCreationResponse createUser(@Valid UserCreationRequest request) {
        var roles = roleRepository.findAllById(request.getRoles());
        UserEntity user = UserEntity.builder()
                .username(request.getUsername())
                .password(request.getPassword())
                .email(request.getEmail())
                .roles(new HashSet<>(roles))
                .build();
        try {
            userRepository.save(user);
            NotificationEvent event = NotificationEvent.builder()
                    .chanel("EMAIL")
                    .recipient(request.getEmail())
                    .subject("Welcome to shop app")
                    .body("Hello " + request.getUsername())
                    .build();

            kafkaTemplate.send("notification-delivery", event);

        } catch (DataIntegrityViolationException e) {
            throw new AppException(ErrorCode.USER_EXISTED);
        }
        return userMapper.toUserCreationResponse(user);
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
//    @CachePut(value = "users", key = "#userId")
    public UserUpdatedResponse updateUser(Long userId, @Valid UserUpdatedRequest request) {
        var roles = roleRepository.findAllById(request.getRoles());
        UserEntity user = userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setAvatar(request.getAvatar());
        user.setAddress(request.getAddress());
        user.setDob(request.getDob());
        user.setRoles(new HashSet<>(roles));

        try {
            return userMapper.toUserUpdatedResponse(userRepository.save(user));
        } catch (DataIntegrityViolationException e) {
            throw new AppException(ErrorCode.EMAIL_OR_PHONE_EXISTED);
        }
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
//    @Cacheable(value = "allUsers")
    public List<UserResponse> getAllUsers() {
        List<UserEntity> users = userRepository.findAllByDeletedAtIsNull();
        if (users.isEmpty()) {
            throw new AppException(ErrorCode.USER_NOT_FOUND);
        }
        return users.stream()
                .map(userMapper::toResponse)
                .toList();
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
//    @Cacheable(value = "users", key = "#userId")
    public UserResponse getUserById(Long userId) {
        UserEntity user = userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        return userMapper.toResponse(user);
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
//    @CacheEvict(value = "users", key = "#userId")
    public void deleteUserById(Long userId) {
        UserEntity user = userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        user.setDeletedAt(LocalDateTime.now());
        userRepository.save(user);
    }

    @Override
    public UserResponse loadUserFromToken(String authHeader) throws ParseException, JOSEException {
        String token = jwtUtil.extractToken(authHeader);
        var signJwt = jwtUtil.verifyToken(token, false);

        String userId = signJwt.getJWTClaimsSet().getSubject();

        UserEntity user = userRepository.findByIdAndDeletedAtIsNull(Long.valueOf(userId))
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional
    public UserUpdatedResponse updateProfile(String authHeader, MultipartFile avatar, UpdateProfileRequest request)
            throws ParseException, JOSEException, IOException {
        String token = jwtUtil.extractToken(authHeader);

        var signJwt = jwtUtil.verifyToken(token, false);

        String userId = signJwt.getJWTClaimsSet().getSubject();
        UserEntity user = userRepository.findByIdAndDeletedAtIsNull(Long.valueOf(userId))
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        //cap nhat avatar
        if (avatar != null && !avatar.isEmpty()) {
            if (user.getAvatar() != null) {
                deleteImgUrlUtil.deleteUrl(user.getAvatar());
            }
            Map<String, String> fileParam = FileParamUtil.getInstance().buildParams(
                    user.getId(),
                    OwnerType.USER_AVATAR,
                    true,
                    0,
                    "Avatar " + user.getUsername()
            );
            var newAvatar = fileManagementService.uploadFile(avatar,fileParam);
            user.setAvatar(newAvatar.getUrl());
        }
        updateIfNotNull(user::setPhone, request.getPhone());
        updateIfNotNull(user::setFirstName, request.getFirstName());
        updateIfNotNull(user::setLastName, request.getLastName());
        updateIfNotNull(user::setAddress, request.getAddress());
        updateIfNotNull(user::setDob, request.getDob());

        return userMapper.toUserUpdatedResponse(userRepository.save(user));
    }

    @Override
    public UserResponseReview getUserReview(Long id) {

        var user = userRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        return userMapper.toUserResponseReview(user);
    }
    @Override
    @Transactional
    public String cloneUser(int i) {
        final int BATCH_SIZE = 1000;
        int totalBatches = (i + BATCH_SIZE - 1) / BATCH_SIZE;

        // Pre-create Faker outside loop
        Faker faker = new Faker(new Locale("vi", "VN"));
        LocalDate minDate = LocalDate.of(1960, 1, 1);
        LocalDate maxDate = LocalDate.of(2005, 12, 31);
        long daysBetween = ChronoUnit.DAYS.between(minDate, maxDate);
        Random random = new Random();

        for (int batch = 0; batch < totalBatches; batch++) {
            int batchStart = batch * BATCH_SIZE;
            int batchEnd = Math.min(batchStart + BATCH_SIZE, i);
            int batchCount = batchEnd - batchStart;
            long timestamp = System.currentTimeMillis();
            int randomNum = ThreadLocalRandom.current().nextInt(1000, 9999);
            List<UserEntity> users = new ArrayList<>(batchCount);

            for (int j = 0; j < batchCount; j++) {
                String baseUsername = removeVietnameseTones(faker.name().username());
                String username = baseUsername + "_" + System.currentTimeMillis() + ThreadLocalRandom.current().nextInt(1000, 9999);

                // Generate unique email
                String emailPrefix = removeVietnameseTones(faker.name().firstName().toLowerCase())
                        + "." + removeVietnameseTones(faker.name().lastName().toLowerCase())
                        + timestamp + randomNum;
                String email = emailPrefix + "@" + faker.internet().domainName();

                // Generate random date efficiently
                long randomDays = ThreadLocalRandom.current().nextLong(daysBetween);
                Date dob = Date.valueOf(minDate.plusDays(randomDays));

                UserEntity user = UserEntity.builder()
                        .username(username)
                        .password(passwordEncoder.encode(username))
                        .firstName(faker.name().firstName())
                        .lastName(faker.name().lastName())
                        .address(faker.address().streetAddress())
                        .dob(dob)
                        .email(email)
                        .phone(generateVietnamesePhone())
                        .avatar(faker.avatar().image())
                        .ipAddress(faker.internet().ipV4Address())
                        .active(true)
                        .ban(false)
                        .build();
                users.add(user);
            }

            userRepository.saveAll(users);
            userRepository.flush(); // Force write to DB
            users.clear(); // Free memory

            // Optional: Log progress
            if ((batch + 1) % 10 == 0) {
                System.out.println("Processed: " + (batch + 1) + "/" + totalBatches + " batches");
            }
        }

        return "Successfully created " + i + " users";
    }
    private String generateVietnamesePhone() {
        String[] prefixes = {"03", "05", "07", "08", "09"}; // Vietnamese mobile prefixes
        String prefix = prefixes[ThreadLocalRandom.current().nextInt(prefixes.length)];

        // Generate remaining 8 digits
        StringBuilder phone = new StringBuilder(prefix);
        for (int i = 0; i < 8; i++) {
            phone.append(ThreadLocalRandom.current().nextInt(10));
        }

        return phone.toString();
    }
    private String removeVietnameseTones(String str) {
        if (str == null) return null;

        String result = str.toLowerCase();

        // Remove Vietnamese tones
        result = result.replaceAll("[àáạảãâầấậẩẫăằắặẳẵ]", "a");
        result = result.replaceAll("[èéẹẻẽêềếệểễ]", "e");
        result = result.replaceAll("[ìíịỉĩ]", "i");
        result = result.replaceAll("[òóọỏõôồốộổỗơờớợởỡ]", "o");
        result = result.replaceAll("[ùúụủũưừứựửữ]", "u");
        result = result.replaceAll("[ỳýỵỷỹ]", "y");
        result = result.replaceAll("đ", "d");

        return result;
    }

    private <T> void  updateIfNotNull(Consumer<T> setter, T value) {
        if (value != null && (!(value instanceof String) ||  !((String) value).isBlank())) {
            setter.accept(value);
        }
    }
}
