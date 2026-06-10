package com.duytranth28_38.ShopApp.repository.file;

import com.duytranth28_38.ShopApp.dto.FileInfoDTO;
import com.duytranth28_38.ShopApp.dto.request.file.FileUploadRequest;
import com.duytranth28_38.ShopApp.entity.FileManagementEntity;
import com.duytranth28_38.ShopApp.exception.AppException;
import com.duytranth28_38.ShopApp.exception.ErrorCode;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.apache.commons.io.FileUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Repository;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.stream.Collectors;

@Repository
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FileRepository {

    @Value("${app.file.storage-dir}")
    String storageDir;

    @Value("${app.file.download-prefix}")
    String urlPrefix;

    @Value("${app.file.allowed-extensions}")
    String allowedExtension;

    public FileInfoDTO store(FileUploadRequest request) throws IOException {
        validateImageFile(request.getFile());
        Path folder = Paths.get(storageDir);
        String fileExtension = StringUtils.getFilenameExtension(request.getFile().getOriginalFilename());

        String fileName = Objects.isNull(fileExtension)
                ? UUID.randomUUID().toString()
                : UUID.randomUUID().toString() + "." + fileExtension;

        Path filePath = folder.resolve(fileName).normalize().toAbsolutePath(); // đường dẫn tuyệt đối
        Files.copy(request.getFile().getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        return FileInfoDTO.builder()
                .name(fileName)
                .size(request.getFile().getSize())
                .contentType(request.getFile().getContentType())
                .md5CheckSum(DigestUtils.md5DigestAsHex(request.getFile().getInputStream()))
                .path(filePath.toString())
                .url(urlPrefix + fileName)
                .altText(request.getAltText())
                .displayOrder(request.getDisplayOrder())
                .isPrimary(request.getIsPrimary())
                .ownerId(request.getOwnerId())
                .ownerType(request.getOwnerType())
                .uploadBy(request.getUploadBy())
                .uploadAt(request.getUploadAt())
                .originalFilename(request.getFile().getOriginalFilename())
                .build();
    }
    public Resource read(FileManagementEntity fileManagement) throws IOException {
        var data = Files.readAllBytes(Path.of(fileManagement.getPath()));
        return new ByteArrayResource(data);
    }

    public void delete(String fileName) {
        Path path = Paths.get(storageDir,fileName);
        try {
            if (!Files.deleteIfExists(path)) {
                throw new AppException(ErrorCode.FILE_NOT_FOUND);
            }
        } catch (IOException e) {
            throw new AppException(ErrorCode.FILE_NOT_DELETE);
        }
    }



    public void deletedAllFiles() {
        File directory = new File(storageDir);
        try {
            if (directory.exists() && directory.isDirectory()) {
                FileUtils.cleanDirectory(directory);
            } else {
                throw new AppException(ErrorCode.DIRECTORY_NOT_EXISTED);
            }
        } catch (IOException e) {
            throw new AppException(ErrorCode.FILE_NOT_DELETE);
        }
    }

    private void validateImageFile(MultipartFile file) {
        assertThat(!file.isEmpty(), ErrorCode.FILE_NOT_EMPTY);

        String fileExtension = StringUtils.getFilenameExtension(file.getOriginalFilename());
        assertThat(fileExtension != null, ErrorCode.FILE_EXTENSION_IS_NULL);

        Set<String> allowedExtSet = Arrays.stream(allowedExtension.split(","))
                .map(String::trim)
                .map(String::toLowerCase)
                .collect(Collectors.toSet());
        if (!allowedExtSet.contains(fileExtension.toLowerCase())) {
            throw new AppException(
                    ErrorCode.FILE_EXTENSION_NOT_ALLOWED,
                    String.format(ErrorCode.FILE_EXTENSION_NOT_ALLOWED.getMessage(), allowedExtension)
            );
        }
        String contentType = file.getContentType();
        assertThat(!(contentType == null || !contentType.startsWith("image/")),ErrorCode.FILE_NOT_MIME_TYPE_IMG);

        Set<String> allowedMimeTypes = Set.of(
                "image/jpeg", "image/jpg", "image/png",
                "image/gif", "image/webp"
        );
        if (!allowedMimeTypes.contains(contentType.toLowerCase())) {
            throw new IllegalArgumentException("Định dạng ảnh không được hỗ trợ: " + contentType);
        }
    }

    private void assertThat(boolean condition, ErrorCode errorCode) {
        if (!condition) throw new AppException(errorCode);
    }
}
