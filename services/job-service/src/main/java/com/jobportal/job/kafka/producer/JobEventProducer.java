package com.jobportal.job.kafka.producer;

import com.jobportal.job.entity.Job;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class JobEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishJobCreated(Job job) {
        Map<String, Object> event = new HashMap<>();
        event.put("jobId", job.getId().toString());
        event.put("companyId", job.getCompanyId().toString());
        event.put("postedBy", job.getPostedByUserId().toString());
        event.put("title", job.getTitle());
        event.put("eventType", "JOB_CREATED");

        kafkaTemplate.send("job.created", event);
        log.info("Published job.created event for job: {}", job.getTitle());
    }

    public void publishJobPublished(Job job) {
        Map<String, Object> event = new HashMap<>();
        event.put("jobId", job.getId().toString());
        event.put("companyId", job.getCompanyId().toString());
        event.put("title", job.getTitle());
        event.put("description", job.getDescription());
        event.put("location", job.getLocation());
        event.put("employmentType", job.getEmploymentType().toString());
        event.put("eventType", "JOB_PUBLISHED");

        kafkaTemplate.send("job.published", event);
        log.info("Published job.published event for job: {}", job.getTitle());
    }

    public void publishJobUpdated(Job job) {
        Map<String, Object> event = new HashMap<>();
        event.put("jobId", job.getId().toString());
        event.put("title", job.getTitle());
        event.put("eventType", "JOB_UPDATED");

        kafkaTemplate.send("job.updated", event);
        log.info("Published job.updated event for job: {}", job.getTitle());
    }

    public void publishJobClosed(Job job) {
        Map<String, Object> event = new HashMap<>();
        event.put("jobId", job.getId().toString());
        event.put("eventType", "JOB_CLOSED");

        kafkaTemplate.send("job.closed", event);
        log.info("Published job.closed event for job: {}", job.getTitle());
    }

    public void publishJobExpired(Job job) {
        Map<String, Object> event = new HashMap<>();
        event.put("jobId", job.getId().toString());
        event.put("eventType", "JOB_EXPIRED");

        kafkaTemplate.send("job.expired", event);
        log.info("Published job.expired event for job: {}", job.getTitle());
    }
}
