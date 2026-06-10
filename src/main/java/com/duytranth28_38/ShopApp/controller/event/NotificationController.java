package com.duytranth28_38.ShopApp.controller.event;

import com.duytranth28_38.ShopApp.dto.request.event.EmailRequest;
import com.duytranth28_38.ShopApp.service.interfaces.IEmailService;
import event.dto.NotificationEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class NotificationController {
    IEmailService emailService;

    @NonFinal
    @Value("${event.notification.email-send}")
    String emailSend;

    @KafkaListener(topics = "notification-delivery")
    public void listenNotificationDelivery(NotificationEvent message) { //khi có data từ topic -> tự động map vàp param
        emailService.sendEmail(EmailRequest.builder()
                        .from(emailSend)
                        .to(message.getRecipient())
                        .subject(message.getSubject())
                        .html(message.getBody())
                .build());
    }
}
