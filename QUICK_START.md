# Quick Start Guide

## What Has Been Created

### ✅ COMPLETE IMPLEMENTATIONS (2 Services)

#### 1. USER-SERVICE (Port 8082)
Fully functional user management service with:
- User registration (JOBSEEKER, EMPLOYER, ADMIN roles)
- Email verification workflow
- Password reset workflow
- Account management
- Internal credentials endpoint for Auth Service
- Kafka event publishing

**Files:** 24 files including entities, repositories, services, controllers, DTOs, config
**Database:** user_db with 3 tables
**Test:** `cd services/user-service && ../../gradlew bootRun`
**Access:** http://localhost:8082/swagger-ui.html

#### 2. PROFILE-SERVICE (Port 8083)
Fully functional profile management service with:
- Job seeker profile CRUD
- Experience management
- Education management
- Skills management
- Certification management
- JSONB for preferred locations
- Kafka event publishing

**Files:** 26 files including all layers
**Database:** profile_db with 5 tables
**Test:** `cd services/profile-service && ../../gradlew bootRun`
**Access:** http://localhost:8083/swagger-ui.html

---

### 🔲 SKELETON SERVICES (9 Services)

Each has complete directory structure + configuration:
- ✅ Main Application class
- ✅ build.gradle
- ✅ application.yml (with database, Eureka, Kafka config)
- ✅ Dockerfile
- ✅ SecurityConfig
- ✅ GlobalExceptionHandler
- ✅ Placeholder Flyway migration
- ✅ Empty package structure ready for implementation

**Services:**
1. resume-service (Port 8084, DB: resume_db)
2. company-service (Port 8085, DB: company_db)
3. job-service (Port 8086, DB: job_db)
4. application-service (Port 8087, DB: application_db)
5. search-service (Port 8088, DB: search_db)
6. saved-items-service (Port 8089, DB: saved_items_db)
7. notification-service (Port 8090, DB: notification_db)
8. analytics-service (Port 8091, DB: analytics_db)
9. admin-service (Port 8092, DB: admin_db)

---

## How to Use This Project

### Step 1: Review Documentation

Read in this order:
1. **README.md** - Project overview, architecture, getting started
2. **ARCHITECTURE.md** - Complete system design (database schemas, API contracts, Kafka events)
3. **IMPLEMENTATION_STATUS.md** - Current status, completed services, roadmap
4. **MICROSERVICES_IMPLEMENTATION_GUIDE.md** - Code templates, patterns, implementation checklist

### Step 2: Test Completed Services

#### USER-SERVICE
```bash
cd services/user-service
../../gradlew bootRun
```

Open browser: http://localhost:8082/swagger-ui.html

Try:
- POST /api/users/register (create user)
- GET /api/users/me (get current user)
- POST /api/users/verify-email
- POST /api/users/forgot-password

#### PROFILE-SERVICE
```bash
cd services/profile-service
../../gradlew bootRun
```

Open browser: http://localhost:8083/swagger-ui.html

Try:
- POST /api/profiles/me (create profile)
- POST /api/profiles/me/experiences
- POST /api/profiles/me/educations
- POST /api/profiles/me/skills

### Step 3: Implement Remaining Services

Follow this priority order:

#### HIGH PRIORITY (Week 1-2)
1. **COMPANY-SERVICE** - Required by Job Service
   - Follow: MICROSERVICES_IMPLEMENTATION_GUIDE.md
   - Reference: ARCHITECTURE.md section 3.5 (database), 4.5 (endpoints)
   - Use PROFILE-SERVICE as template (similar complexity)

2. **RESUME-SERVICE** - Required by Application Service
   - Add dependency: AWS S3 SDK or MinIO client
   - Add dependency: Apache Tika for parsing
   - Reference: ARCHITECTURE.md section 3.4, 4.4

3. **JOB-SERVICE** - Core business entity
   - Integrate with Company Service (REST call)
   - Add Kafka producer for job events
   - Reference: ARCHITECTURE.md section 3.6, 4.6

4. **APPLICATION-SERVICE** - Core transactional flow
   - Integrate with Job Service and Resume Service
   - Add unique constraint (jobId, applicantUserId)
   - Add Kafka producer for application events
   - Reference: ARCHITECTURE.md section 3.7, 4.7

#### MEDIUM PRIORITY (Week 3)
5. **SEARCH-SERVICE** - Enables search functionality
   - Add dependency: Spring Data Elasticsearch
   - Add Kafka consumers for indexing
   - Reference: ARCHITECTURE.md section 3.8, 4.8

6. **NOTIFICATION-SERVICE** - Enables alerts
   - Add dependency: Spring Boot Starter Mail
   - Add Kafka consumers for notification events
   - Reference: ARCHITECTURE.md section 3.10, 4.10

#### LOW PRIORITY (Week 4)
7. **SAVED-ITEMS-SERVICE**
8. **ANALYTICS-SERVICE**
9. **ADMIN-SERVICE**

### Step 4: Implementation Pattern

For each service, follow this checklist:

#### A. Create Entities
```bash
cd services/{service}/src/main/java/com/jobportal/{service}/entity
```
- Review ARCHITECTURE.md section 3 for schema
- Create entity classes with JPA annotations
- Use Lombok (@Data, @Builder, @Entity)
- Add @PrePersist, @PreUpdate for timestamps

#### B. Create Repositories
```bash
cd ../repository
```
- Extend JpaRepository<Entity, UUID>
- Add custom query methods if needed

#### C. Create DTOs
```bash
cd ../dto/request
cd ../response
```
- Request DTOs with validation (@NotBlank, @Email, etc.)
- Response DTOs without validation
- Use Lombok @Data

#### D. Implement Service Layer
```bash
cd ../../service
cd impl
```
- Create interface with method signatures
- Create implementation with business logic
- Add @Service, @Transactional, @RequiredArgsConstructor
- Add Kafka event publishing where needed

#### E. Implement Controller
```bash
cd ../../controller
```
- Add @RestController, @RequestMapping
- Add Swagger annotations (@Tag, @Operation)
- Use ApiResponse wrapper from common-lib
- Extract userId from @RequestHeader("X-User-Id")

#### F. Complete Database Migration
```bash
cd ../../../resources/db/migration
```
- Update V1__init_schema.sql
- Copy schema from ARCHITECTURE.md section 3
- Add indexes on foreign keys and frequently queried columns

#### G. Test
```bash
cd ../../../../../../../../..
./gradlew :services:{service}:bootRun
```
- Access http://localhost:{port}/swagger-ui.html
- Test all endpoints
- Verify database tables created
- Check Kafka events published

---

## Common Issues & Solutions

### Issue: Service won't start
**Solution:**
- Check if Eureka is running (port 8761)
- Verify PostgreSQL is running and database exists
- Check application.yml configuration

### Issue: Database connection failed
**Solution:**
```bash
# Create database
psql -U postgres
CREATE DATABASE {service}_db;
```

### Issue: Flyway migration failed
**Solution:**
- Check V1__init_schema.sql syntax
- Verify database user has CREATE TABLE permissions
- Check if tables already exist (drop if testing)

### Issue: Kafka connection failed
**Solution:**
- Start Kafka: `docker-compose up -d kafka zookeeper`
- Check broker address in application.yml

---

## File Structure Quick Reference

```
service-name-service/
├── build.gradle                              ✅ Created
├── Dockerfile                                ✅ Created
├── src/
│   └── main/
│       ├── java/com/jobportal/{service}/
│       │   ├── {Service}Application.java     ✅ Created
│       │   ├── config/
│       │   │   └── SecurityConfig.java       ✅ Created
│       │   ├── controller/
│       │   │   └── {Entity}Controller.java   🔲 TODO
│       │   ├── dto/
│       │   │   ├── request/
│       │   │   │   └── Create{Entity}Request.java  🔲 TODO
│       │   │   └── response/
│       │   │       └── {Entity}Response.java       🔲 TODO
│       │   ├── entity/
│       │   │   └── {Entity}.java             🔲 TODO
│       │   ├── exception/
│       │   │   └── GlobalExceptionHandler.java  ✅ Created
│       │   ├── kafka/
│       │   │   ├── producer/
│       │   │   │   └── {Entity}EventProducer.java  🔲 TODO (if needed)
│       │   │   └── consumer/
│       │   │       └── {Event}Consumer.java        🔲 TODO (if needed)
│       │   ├── repository/
│       │   │   └── {Entity}Repository.java   🔲 TODO
│       │   └── service/
│       │       ├── {Entity}Service.java      🔲 TODO
│       │       └── impl/
│       │           └── {Entity}ServiceImpl.java  🔲 TODO
│       └── resources/
│           ├── application.yml               ✅ Created
│           └── db/migration/
│               └── V1__init_schema.sql       ✅ Placeholder (needs schema)
```

---

## Code Templates

### Entity Template
```java
@Entity
@Table(name = "table_name")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EntityName {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String field1;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
```

### Repository Template
```java
@Repository
public interface EntityRepository extends JpaRepository<Entity, UUID> {
    Optional<Entity> findBySomeField(String value);
}
```

### Service Template
```java
@Service
@RequiredArgsConstructor
@Slf4j
public class EntityServiceImpl implements EntityService {

    private final EntityRepository repository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Override
    @Transactional
    public EntityResponse create(CreateEntityRequest request) {
        Entity entity = Entity.builder()
                .field1(request.getField1())
                .build();

        entity = repository.save(entity);

        // Publish Kafka event
        Map<String, Object> event = new HashMap<>();
        event.put("entityId", entity.getId().toString());
        kafkaTemplate.send("entity.created", event);

        return mapToResponse(entity);
    }
}
```

### Controller Template
```java
@RestController
@RequestMapping("/api/entities")
@RequiredArgsConstructor
@Tag(name = "Entity Management")
public class EntityController {

    private final EntityService service;

    @PostMapping
    @Operation(summary = "Create entity")
    public ResponseEntity<ApiResponse<EntityResponse>> create(
            @RequestHeader("X-User-Id") UUID userId,
            @Valid @RequestBody CreateEntityRequest request) {
        EntityResponse response = service.create(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Entity created successfully"));
    }
}
```

---

## Next Steps

1. **Choose a service to implement** (recommend COMPANY-SERVICE first)
2. **Read ARCHITECTURE.md section** for that service
3. **Follow implementation pattern** above
4. **Use USER-SERVICE and PROFILE-SERVICE** as reference
5. **Test thoroughly** before moving to next service

---

## Resources

- **Full Architecture:** ARCHITECTURE.md
- **Implementation Guide:** MICROSERVICES_IMPLEMENTATION_GUIDE.md
- **Current Status:** IMPLEMENTATION_STATUS.md
- **Project Overview:** README.md

---

**Last Updated:** 2026-01-04
**Ready to Code:** YES
**Estimated Time per Service:** 3-4 hours
