package com.duytranth28_38.ShopApp.service.impl;

import com.duytranth28_38.ShopApp.dto.request.payment.QRCodeCreationRequest;
import com.duytranth28_38.ShopApp.dto.request.payment.QRCodeStatusRequest;
import com.duytranth28_38.ShopApp.dto.request.payment.SepayWebhookRequest;
import com.duytranth28_38.ShopApp.dto.response.payment.QRCodeCreationResponse;
import com.duytranth28_38.ShopApp.dto.response.payment.QRCodeStatusResponse;
import com.duytranth28_38.ShopApp.entity.*;
import com.duytranth28_38.ShopApp.enums.PaymentStatus;
import com.duytranth28_38.ShopApp.enums.Status;
import com.duytranth28_38.ShopApp.exception.AppException;
import com.duytranth28_38.ShopApp.exception.ErrorCode;
import com.duytranth28_38.ShopApp.mapper.QRCodeMapper;
import com.duytranth28_38.ShopApp.repository.OrderRepository;
import com.duytranth28_38.ShopApp.repository.ProductRepository;
import com.duytranth28_38.ShopApp.repository.QRCodeRepository;
import com.duytranth28_38.ShopApp.repository.SepayRepository;
import com.duytranth28_38.ShopApp.service.interfaces.IPaymentService;
import com.duytranth28_38.ShopApp.utils.ParamUrlUtil;
import com.duytranth28_38.ShopApp.utils.SecurityUtils;
import com.duytranth28_38.ShopApp.utils.email.SendEmailUtil;
import com.duytranth28_38.ShopApp.utils.email.order.EmailPaymentSuccessUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.UnsupportedEncodingException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PaymentServiceImpl implements IPaymentService {

    private final SendEmailUtil sendEmailUtil;
    @NonFinal
    @Value("${app.sepay.accountNumber}")
    String accountNumber;

    @NonFinal
    @Value("${app.sepay.bankName}")
    String bankName;

    @NonFinal
    @Value("${app.sepay.accountName}")
    String accountName;

    @NonFinal
    @Value("${app.sepay.prefixContent}")
    String prefixContent;

    @NonFinal
    @Value("${app.sepay.suffixContent}")
    String suffixContent;

    @NonFinal
    @Value("${app.sepay.qrCode.url}")
    String qrcodeUrl;

    QRCodeRepository qrCodeRepository;
    QRCodeMapper qrCodeMapper;
    SecurityUtils securityUtils;
    SepayRepository sepayRepository;
    OrderRepository orderRepository;
    ProductRepository productRepository;

    @Override
    @Transactional
    public QRCodeCreationResponse generateQRCode(QRCodeCreationRequest request, HttpServletRequest httpServletRequest)
            throws UnsupportedEncodingException {

        String ipAddress = securityUtils.getClientIp(httpServletRequest);
        String transactionContent = prefixContent + request.getOrderId() + suffixContent;

        Map<String, String> paramUrl = new HashMap<>();
        paramUrl.put("acc",accountNumber);
        paramUrl.put("bank", bankName);
        paramUrl.put("amount",String.valueOf(request.getAmount()));
        paramUrl.put("des",transactionContent);
        paramUrl.put("template","compact");

        String queryUrl = ParamUrlUtil.getInstance().append(paramUrl);
        String paymentUrl = qrcodeUrl + "?" + queryUrl;

        QRCodeEntity qrcode = QRCodeEntity.builder()
                .userId(securityUtils.getCurrentUserId())
                .orderId(request.getOrderId())
                .accountNumber(accountNumber)
                .bankName(bankName)
                .accountName(accountName)
                .ipAddress(ipAddress)
                .amount(request.getAmount())
                .transactionContent(transactionContent)
                .url(paymentUrl)
                .status(PaymentStatus.PENDING.name())
                .build();

        return qrCodeMapper.toQrCodeCreationResponse(qrCodeRepository.save(qrcode));
    }

    @Override
    public QRCodeStatusResponse getStatusQR(QRCodeStatusRequest request) {

        String userId = securityUtils.getCurrentUserId();
        var qrCode = qrCodeRepository.findByUserIdAndUrlAndDeletedFalse(userId, request.getUrl())
                .orElseThrow(() -> new AppException(ErrorCode.QR_NOT_FOUND));

        return QRCodeStatusResponse.builder()
                .status(qrCode.getStatus())
                .build();
    }

    @Override
    @Transactional
    public String sepayWebhooks(SepayWebhookRequest request) {
        //save sepay transaction
        SepayEntity sepay = SepayEntity.builder()
                .sePayTransactionId(request.getId())
                .gateway(request.getGateway())
                .transactionDate(convert(request.getTransactionDate()))
                .accountNumber(request.getAccountNumber())
                .transactionContent(request.getContent())
                .code(request.getCode())
                .transferType(request.getTransferType())
                .amountIn(request.getTransferAmount())
                .accumulated(request.getAccumulated())
                .subAccount(request.getSubAccount())
                .referenceNumber(request.getReferenceCode())
                .body(request.getDescription())
                .build();
        sepay = sepayRepository.save(sepay);
        //update status qr
        String code = sepay.getCode();

        var qrCode = validateQRCode(code);
        qrCode.setStatus(PaymentStatus.SUCCESS.name());
        qrCodeRepository.save(qrCode);
        //update status order
        var order = updateOrder(code);
        //update quantity product
        updateProduct(order);


        return "Payment successful";
    }

    private LocalDateTime convert(String str) {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            return LocalDateTime.parse(str, formatter);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Thời gian không đúng format yyyy-MM-dd HH:mm:ss");
        }
    }

    private QRCodeEntity validateQRCode(String transactionContent) {
        var qrCode = qrCodeRepository.findByTransactionContentAndDeletedFalse(transactionContent)
                .orElseThrow(() -> new AppException(ErrorCode.QR_NOT_FOUND));
        if (qrCode.getStatus().equals(PaymentStatus.SUCCESS.name())) {
            throw new AppException(ErrorCode.QR_PAIR);
        } else if (qrCode.getStatus().equals(PaymentStatus.CANCEL.name())) {
            throw new AppException(ErrorCode.QR_CANCEL);
        }
        return qrCode;
    }

    private Long extractOrderNumber(String code) {

        if (!code.startsWith(prefixContent) || !code.endsWith(suffixContent)) {
            throw new IllegalArgumentException("Mã đơn hàng không đúng định dạng DHxxxTVD");
        }
        return Long.valueOf(code.substring(2, code.length() - 3));
    }

    private OrderEntity updateOrder(String code) {
        var order = orderRepository.findByIdAndDeletedAtIsNull(extractOrderNumber(code))
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));
        if (!order.getStatus().equals(Status.AWAITING_PAYMENT.name())) {
            throw new AppException(ErrorCode.ORDER_INVALID);
        }
        //save
        order.setStatus(Status.PENDING.name());
        order.setPaymentDate(LocalDateTime.now());
        order.setPaymentStatus(true);

        //send email
        sendEmailUtil.send(order.getEmail(), EmailPaymentSuccessUtil.getInstance().SUBJECT,
                EmailPaymentSuccessUtil.getInstance().body(order));
        return orderRepository.save(order);
    }

    private void updateProduct(OrderEntity orderEntity) {
        for (OrderDetailsEntity detail: orderEntity.getOrderDetails()) {
            var product = detail.getProduct();
            int quantity = detail.getQuantity();

            if (product == null) {
                throw new AppException(ErrorCode.PRODUCT_NOT_FOUND);
            }

            int newStock = product.getStockQuantity() - quantity;
            if (newStock < 0) {
                throw new AppException(ErrorCode.PRODUCT_OUT_OF_STOCK);
            }
            product.setStockQuantity(newStock);
            productRepository.save(product);
        }
    }
}
