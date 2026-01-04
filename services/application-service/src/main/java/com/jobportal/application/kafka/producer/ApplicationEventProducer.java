package com.jobportal.application.kafka.producer;

import com.jobportal.application.entity.Application;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class ApplicationEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishApplicationSubmitted(Application application) {
        Map<String, Object> event = new HashMap<>();
        event.put("applicationId", application.getId().toString());
        event.put("jobId", application.getJobId().toString());
        event.put("applicantId", application.getApplicantUserId().toString());
        event.put("eventType", "APPLICATION_SUBMITTED");

        kafkaTemplate.send("application.submitted", event);
        log.info("Published application.submitted event");
    }

    public void publishApplicationStatusChanged(Application application, Application.ApplicationStatus oldStatus) {
        Map<String, Object> event = new HashMap<>();
        event.put("applicationId", application.getId().toString());
        event.put("oldStatus", oldStatus.toString());
        event.put("newStatus", application.getStatus().toString());
        event.put("eventType", "APPLICATION_STATUS_CHANGED");

        kafkaTemplate.send("application.status_changed", event);
        log.info("Published application.status_changed event");
    }
}
