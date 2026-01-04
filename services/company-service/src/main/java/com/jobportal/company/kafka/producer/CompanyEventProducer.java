package com.jobportal.company.kafka.producer;

import com.jobportal.company.entity.Company;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class CompanyEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishCompanyCreated(Company company) {
        Map<String, Object> event = new HashMap<>();
        event.put("companyId", company.getId().toString());
        event.put("companyName", company.getName());
        event.put("slug", company.getSlug());
        event.put("industry", company.getIndustry());
        event.put("eventType", "COMPANY_CREATED");

        kafkaTemplate.send("company.created", event);
        log.info("Published company.created event for company: {}", company.getName());
    }

    public void publishCompanyVerified(Company company) {
        Map<String, Object> event = new HashMap<>();
        event.put("companyId", company.getId().toString());
        event.put("companyName", company.getName());
        event.put("status", company.getStatus().toString());
        event.put("eventType", "COMPANY_VERIFIED");

        kafkaTemplate.send("company.verified", event);
        log.info("Published company.verified event for company: {}", company.getName());
    }
}
