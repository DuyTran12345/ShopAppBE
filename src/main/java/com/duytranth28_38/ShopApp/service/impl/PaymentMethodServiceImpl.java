package com.duytranth28_38.ShopApp.service.impl;

import com.duytranth28_38.ShopApp.dto.request.payment.PaymentMethodCreationRequest;
import com.duytranth28_38.ShopApp.dto.request.payment.PaymentMethodUpdatedRequest;
import com.duytranth28_38.ShopApp.dto.response.payment.PaymentMethodCreationResponse;
import com.duytranth28_38.ShopApp.dto.response.payment.PaymentMethodResponse;
import com.duytranth28_38.ShopApp.dto.response.payment.PaymentMethodUpdatedResponse;
import com.duytranth28_38.ShopApp.entity.PaymentMethodEntity;
import com.duytranth28_38.ShopApp.exception.AppException;
import com.duytranth28_38.ShopApp.exception.ErrorCode;
import com.duytranth28_38.ShopApp.mapper.PaymentMethodMapper;
import com.duytranth28_38.ShopApp.repository.PaymentMethodRepository;
import com.duytranth28_38.ShopApp.service.interfaces.IPaymentMethodService;
import com.duytranth28_38.ShopApp.utils.SecurityUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PaymentMethodServiceImpl implements IPaymentMethodService {

    PaymentMethodRepository paymentMethodRepository;

    PaymentMethodMapper paymentMethodMapper;

    SecurityUtils securityUtils;

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public PaymentMethodCreationResponse createPaymentMethod(PaymentMethodCreationRequest request) {
        PaymentMethodEntity paymentMethod = paymentMethodMapper.toPaymentMethodCreation(request);
        paymentMethod.setOnline(true);
        try {
            return paymentMethodMapper.toPaymentMethodCreationResponse(paymentMethodRepository.save(paymentMethod));
        } catch (DataIntegrityViolationException e) {
            throw new AppException(ErrorCode.PAYMENT_METHOD_ALREADY_EXISTS);
        }

    }

    @Override
    public PaymentMethodResponse getPaymentMethodByCode(String code) {
        var paymentMethod = securityUtils.hasRole("ADMIN")
                ? paymentMethodRepository.findByCode(code)
                    .orElseThrow(() -> new AppException(ErrorCode.PAYMENT_METHOD_NOT_FOUND))
                : paymentMethodRepository.findByCodeAndDeletedAtIsNull(code)
                    .orElseThrow(() -> new AppException(ErrorCode.PAYMENT_METHOD_NOT_FOUND));
        return paymentMethodMapper.toPaymentMethodResponse(paymentMethod);
    }

    @Override
    public List<PaymentMethodResponse> getPaymentMethods() {
        var paymentMethods = securityUtils.hasRole("ADMIN")
                ? paymentMethodRepository.findAll()
                : paymentMethodRepository.findAllByDeletedAtIsNull();
        if (paymentMethods.isEmpty()) throw new AppException(ErrorCode.PAYMENT_METHOD_NOT_FOUND);
        return paymentMethods.stream()
                .map(paymentMethodMapper::toPaymentMethodResponse)
                .toList();
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public PaymentMethodUpdatedResponse updatePaymentMethod(Long id, PaymentMethodUpdatedRequest request) {
        var paymentMethod = paymentMethodRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(()->new AppException(ErrorCode.PAYMENT_METHOD_NOT_FOUND));
        paymentMethodMapper.updatePaymentMethodFormRequest(request,paymentMethod);
        return paymentMethodMapper.toPaymentMethodUpdatedResponse(paymentMethod);
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void deletePaymentMethodById(Long id) {
        var paymentMethod = paymentMethodRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(()->new AppException(ErrorCode.PAYMENT_METHOD_NOT_FOUND));
        paymentMethod.setDeletedAt(LocalDateTime.now());
        paymentMethodRepository.save(paymentMethod);
    }

    @Override
    public List<PaymentMethodResponse> loadAllPaymentMethodToUser() {
        List<PaymentMethodEntity> paymentMethods = paymentMethodRepository
                .findAllByDeletedAtIsNullOrderByDisplayOrderAsc();
        if (paymentMethods.isEmpty()) throw new AppException(ErrorCode.PAYMENT_METHOD_NOT_FOUND);
        return paymentMethods.stream()
                .map(paymentMethodMapper::toPaymentMethodResponse)
                .toList();
    }
}
