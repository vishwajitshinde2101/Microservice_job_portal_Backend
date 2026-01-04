package com.jobportal.profile.kafka.producer;

import com.jobportal.profile.entity.JobSeekerProfile;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class ProfileEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishProfileCreated(JobSeekerProfile profile) {
        Map<String, Object> event = new HashMap<>();
        event.put("userId", profile.getUserId().toString());
        event.put("profileId", profile.getId().toString());
        event.put("fullName", profile.getFullName());
        event.put("headline", profile.getHeadline());
        event.put("currentLocation", profile.getCurrentLocation());
        event.put("eventType", "PROFILE_CREATED");

        kafkaTemplate.send("profile.created", event);
        log.info("Published profile.created event for user: {}", profile.getUserId());
    }

    public void publishProfileUpdated(JobSeekerProfile profile) {
        Map<String, Object> event = new HashMap<>();
        event.put("userId", profile.getUserId().toString());
        event.put("profileId", profile.getId().toString());
        event.put("fullName", profile.getFullName());
        event.put("headline", profile.getHeadline());
        event.put("currentLocation", profile.getCurrentLocation());
        event.put("eventType", "PROFILE_UPDATED");

        kafkaTemplate.send("profile.updated", event);
        log.info("Published profile.updated event for user: {}", profile.getUserId());
    }
}
