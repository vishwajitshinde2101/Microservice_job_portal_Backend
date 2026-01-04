# Microservices Implementation Guide

## Status: COMPLETED SERVICES

### ✅ USER-SERVICE (Port 8082) - COMPLETE
- All entities, repositories, services, controllers created
- DTOs for registration, update, email verification, password reset
- Kafka producer for user events
- Flyway migration with users, email_verification_tokens, password_reset_tokens tables
- Security config, exception handler, Dockerfile

### ✅ PROFILE-SERVICE (Port 8083) - COMPLETE
- All entities: JobSeekerProfile, Experience, Education, Skill, Certification
- Repositories for all entities
- Complete CRUD operations for profile and sub-entities
- Kafka producer for profile events
- Flyway migration with all profile tables
- Security config, exception handler, Dockerfile

## REMAINING SERVICES TO CREATE

The following services follow the same pattern as USER-SERVICE and PROFILE-SERVICE.
Each service needs:

1. build.gradle
2. application.yml
3. Main Application class
4. Entities (based on ARCHITECTURE.md database design)
5. Repository interfaces
6. Service interface and implementation
7. Controller with REST endpoints
8. DTOs (request/response)
9. Flyway migration (V1__init_schema.sql)
10. Dockerfile
11. GlobalExceptionHandler
12. SecurityConfig
13. Kafka Producer/Consumer (where applicable)

---

## RESUME-SERVICE (Port 8084)

### Key Entities
- Resume (id, userId, fileName, fileSize, fileType, storagePath, parsedText, isPrimary, uploadedAt, updatedAt)

### Key Features
- File upload handling (multipart/form-data)
- S3/MinIO integration for file storage
- Resume parsing for search indexing
- Mark resume as primary

### Endpoints
- POST /api/resumes (upload)
- GET /api/resumes (list my resumes)
- GET /api/resumes/{id} (download)
- DELETE /api/resumes/{id}
- PATCH /api/resumes/{id}/primary

---

## COMPANY-SERVICE (Port 8085)

### Key Entities
- Company (id, name, slug, description, logoUrl, website, industry, companySize, headquartersLocation, foundedYear, status, createdAt, updatedAt)
- CompanyAdmin (id, companyId, userId, role, addedAt)

### Key Features
- Company verification workflow
- Multiple admins per company
- Company status: PENDING_VERIFICATION, VERIFIED, SUSPENDED

### Endpoints
- POST /api/companies
- GET /api/companies/{id}
- PUT /api/companies/{id}
- POST /api/companies/{id}/admins
- GET /api/companies/my

---

## JOB-SERVICE (Port 8086)

### Key Entities
- Job (id, companyId, postedByUserId, title, description, requirements, responsibilities, salaryMin, salaryMax, salaryCurrency, location, remotePolicy, employmentType, experienceMinYears, experienceMaxYears, status, applicantCount, viewsCount, postedAt, expiresAt, createdAt, updatedAt)
- JobSkill (id, jobId, skillName, isMandatory)

### Key Features
- Job lifecycle management (DRAFT, ACTIVE, PAUSED, CLOSED, EXPIRED, SUSPENDED)
- Kafka producer for job events
- Integration with Company Service
- Auto-expiry scheduling

### Endpoints
- POST /api/jobs
- GET /api/jobs/{id}
- PUT /api/jobs/{id}
- DELETE /api/jobs/{id}
- PATCH /api/jobs/{id}/publish
- PATCH /api/jobs/{id}/close
- GET /api/jobs/my

---

## APPLICATION-SERVICE (Port 8087)

### Key Entities
- Application (id, jobId, applicantUserId, resumeId, coverLetter, status, appliedAt, updatedAt)
- ApplicationStatusHistory (id, applicationId, oldStatus, newStatus, changedByUserId, changedAt, notes)

### Key Features
- Prevent duplicate applications (unique constraint on jobId + applicantUserId)
- Status tracking (APPLIED, VIEWED, SHORTLISTED, REJECTED, HIRED, WITHDRAWN)
- Kafka producer for application events
- Integration with Job Service and Resume Service

### Endpoints
- POST /api/applications
- GET /api/applications/my
- GET /api/applications/{id}
- PATCH /api/applications/{id}/withdraw
- PATCH /api/applications/{id}/status
- GET /api/applications/job/{jobId}

---

## SEARCH-SERVICE (Port 8088)

### Key Features
- Elasticsearch integration
- Kafka consumer for job/profile events
- Job search with filters
- Candidate search for employers
- Autocomplete suggestions

### Endpoints
- GET /api/search/jobs
- GET /api/search/candidates
- GET /api/search/autocomplete
- POST /api/search/reindex (admin)

### Elasticsearch Indexes
- jobs (title, description, skills, location, salary, etc.)
- profiles (fullName, headline, skills, location, etc.)

---

## SAVED-ITEMS-SERVICE (Port 8089)

### Key Entities
- SavedJob (id, userId, jobId, savedAt)
- SavedCandidate (id, userId, candidateUserId, notes, savedAt)
- SavedSearch (id, userId, searchName, searchQuery (JSONB), emailAlertsEnabled, createdAt)

### Key Features
- Save/unsave jobs (for job seekers)
- Save/unsave candidates (for employers)
- Saved searches with email alerts

### Endpoints
- POST /api/saved/jobs
- GET /api/saved/jobs
- DELETE /api/saved/jobs/{jobId}
- POST /api/saved/candidates
- GET /api/saved/candidates
- POST /api/saved/searches

---

## NOTIFICATION-SERVICE (Port 8090)

### Key Entities
- Notification (id, userId, type, templateCode, payload (JSONB), status, sentAt, createdAt)
- NotificationPreference (id, userId, emailEnabled, smsEnabled, pushEnabled, jobAlerts, applicationUpdates, marketingEmails)

### Key Features
- Kafka consumer for notification events
- Email/SMS/Push notification sending
- Template management
- User preferences

### Endpoints
- GET /api/notifications/preferences
- PUT /api/notifications/preferences
- POST /api/notifications/send (internal)

---

## ANALYTICS-SERVICE (Port 8091)

### Key Entities
- JobViewEvent (id, jobId, userId, viewedAt, source)
- ProfileViewEvent (id, profileUserId, viewedByUserId, viewedAt)
- ApplicationMetric (id, jobId, date, totalApplications, avgTimeToApplyMinutes)
- AggregatedStats (id, metricName, dimension, dimensionValue, metricValue, period, date)

### Key Features
- Kafka consumer for tracking events
- Event ingestion (job views, profile views, application events)
- Aggregated metrics
- Dashboard analytics

### Endpoints
- POST /api/analytics/track (internal)
- GET /api/analytics/jobs/{jobId}/stats
- GET /api/analytics/dashboard

---

## ADMIN-SERVICE (Port 8092)

### Key Entities
- ModerationAction (id, adminUserId, entityType, entityId, action, reason, notes, createdAt)
- ReportedContent (id, reporterUserId, entityType, entityId, reportReason, status, reviewedByAdminId, reviewedAt, createdAt)
- SystemConfig (key, value (JSONB), updatedAt, updatedByAdminId)

### Key Features
- Content moderation
- User/company/job suspension/ban
- Reported content review workflow
- System configuration management

### Endpoints
- POST /api/admin/moderate/job/{jobId}
- POST /api/admin/moderate/profile/{userId}
- GET /api/admin/reports
- PATCH /api/admin/reports/{id}/resolve
- GET /api/admin/config
- PUT /api/admin/config

---

## COMMON PATTERNS

### build.gradle Template
```gradle
dependencies {
    implementation 'org.springframework.boot:spring-boot-starter-web'
    implementation 'org.springframework.boot:spring-boot-starter-data-jpa'
    implementation 'org.springframework.boot:spring-boot-starter-validation'
    implementation 'org.springframework.cloud:spring-cloud-starter-netflix-eureka-client'
    implementation 'org.springframework.kafka:spring-kafka'
    implementation 'org.springframework.boot:spring-boot-starter-security'
    implementation 'org.postgresql:postgresql'
    implementation 'org.flywaydb:flyway-core'
    implementation project(':shared:common-lib')

    // Swagger
    implementation 'org.springdoc:springdoc-openapi-starter-webmvc-ui:2.2.0'

    // Lombok
    compileOnly 'org.projectlombok:lombok'
    annotationProcessor 'org.projectlombok:lombok'

    // Test
    testImplementation 'org.springframework.boot:spring-boot-starter-test'
}
```

### application.yml Template
```yaml
server:
  port: {PORT}

spring:
  application:
    name: {service-name}
  datasource:
    url: jdbc:postgresql://localhost:5432/{db_name}
    username: postgres
    password: postgres
    driver-class-name: org.postgresql.Driver
  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: true
    properties:
      hibernate:
        format_sql: true
        dialect: org.hibernate.dialect.PostgreSQLDialect
  flyway:
    enabled: true
    baseline-on-migrate: true
  kafka:
    bootstrap-servers: localhost:9092
    producer:
      key-serializer: org.apache.kafka.common.serialization.StringSerializer
      value-serializer: org.springframework.kafka.support.serializer.JsonSerializer
    consumer:
      key-deserializer: org.apache.kafka.common.serialization.StringDeserializer
      value-deserializer: org.springframework.kafka.support.serializer.JsonDeserializer
      properties:
        spring.json.trusted.packages: "*"

eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/
  instance:
    prefer-ip-address: true

management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics

springdoc:
  api-docs:
    path: /api-docs
  swagger-ui:
    path: /swagger-ui.html
```

### Dockerfile Template
```dockerfile
FROM eclipse-temurin:17-jdk-alpine
WORKDIR /app
COPY build/libs/*.jar app.jar
EXPOSE {PORT}
ENTRYPOINT ["java", "-jar", "app.jar"]
```

### SecurityConfig Template
```java
package com.jobportal.{service}.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/**", "/swagger-ui/**", "/api-docs/**").permitAll()
                        .anyRequest().authenticated()
                );

        return http.build();
    }
}
```

### GlobalExceptionHandler Template
```java
package com.jobportal.{service}.exception;

import com.jobportal.common.dto.ApiResponse;
import com.jobportal.common.exception.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleNotFound(NotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error(ex.getMessage()));
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ApiResponse<Void>> handleBadRequest(BadRequestException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Map<String, String>>> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error("Validation failed"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGeneral(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("An error occurred: " + ex.getMessage()));
    }
}
```

---

## IMPLEMENTATION NOTES

1. All services follow the same layered architecture:
   - Controller → Service → Repository → Entity
   - DTOs for request/response
   - Kafka for async communication
   - Security config for authentication
   - Global exception handling

2. Database design matches ARCHITECTURE.md section 3 exactly

3. All endpoints match ARCHITECTURE.md section 4 API contracts

4. Kafka topics match ARCHITECTURE.md section 5 event design

5. Use common-lib for shared utilities, exceptions, DTOs, enums

6. All services register with Eureka for service discovery

7. Use Flyway for database migrations

8. Docker images use Eclipse Temurin JDK 17 Alpine

---

## NEXT STEPS

To complete the remaining 9 services, follow these steps for each:

1. Create directory structure
2. Copy templates and customize for the service
3. Implement entities based on ARCHITECTURE.md database design
4. Implement repositories (extend JpaRepository)
5. Implement service interface and implementation
6. Implement controller with REST endpoints
7. Create DTOs for request/response
8. Write Flyway migration SQL
9. Configure Kafka producers/consumers as needed
10. Add service-specific business logic

All code follows Spring Boot best practices, uses Lombok, includes Swagger annotations, and has proper validation.
