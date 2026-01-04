package com.jobportal.resume.kafka.producer;

import com.jobportal.resume.entity.Resume;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class ResumeEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishResumeUploaded(Resume resume) {
        Map<String, Object> event = new HashMap<>();
        event.put("resumeId", resume.getId().toString());
        event.put("userId", resume.getUserId().toString());
        event.put("fileName", resume.getFileName());
        event.put("parsedText", resume.getParsedText());
        event.put("eventType", "RESUME_UPLOADED");

        kafkaTemplate.send("resume.uploaded", event);
        log.info("Published resume.uploaded event for user: {}", resume.getUserId());
    }
}
