package com.jobportal.user.kafka.producer;

import com.jobportal.user.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class UserEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishUserRegistered(User user, String verificationLink) {
        Map<String, Object> event = new HashMap<>();
        event.put("userId", user.getId().toString());
        event.put("email", user.getEmail());
        event.put("role", user.getRole().toString());
        event.put("verificationLink", verificationLink);
        event.put("eventType", "USER_REGISTERED");

        kafkaTemplate.send("user.registered", event);
        log.info("Published user.registered event for user: {}", user.getEmail());
    }

    public void publishEmailChanged(User user, String verificationLink) {
        Map<String, Object> event = new HashMap<>();
        event.put("userId", user.getId().toString());
        event.put("email", user.getEmail());
        event.put("verificationLink", verificationLink);
        event.put("eventType", "EMAIL_CHANGED");

        kafkaTemplate.send("user.email_changed", event);
        log.info("Published user.email_changed event for user: {}", user.getEmail());
    }

    public void publishPasswordResetRequested(User user, String resetLink) {
        Map<String, Object> event = new HashMap<>();
        event.put("userId", user.getId().toString());
        event.put("email", user.getEmail());
        event.put("resetLink", resetLink);
        event.put("eventType", "PASSWORD_RESET_REQUESTED");

        kafkaTemplate.send("user.password_reset_requested", event);
        log.info("Published user.password_reset_requested event for user: {}", user.getEmail());
    }
}
