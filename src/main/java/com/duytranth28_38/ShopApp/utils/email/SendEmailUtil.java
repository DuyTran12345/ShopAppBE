package com.duytranth28_38.ShopApp.utils.email;

import event.dto.NotificationEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SendEmailUtil {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void send(String recipient, String sub, String body) {
        NotificationEvent event = NotificationEvent.builder()
                .chanel("EMAIL")
                .recipient(recipient)
                .subject(sub)
                .body(body)
                .build();
        kafkaTemplate.send("notification-delivery", event);
    }

}
