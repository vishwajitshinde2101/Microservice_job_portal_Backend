#!/bin/bash

# Script to create skeleton files for all remaining microservices
# Run this from the project root directory

BASE_DIR="/Users/rohan/Documents/old laptop data/vishwajit/Microservices Job portal/services"

# Color codes for output
GREEN='\033[0;32m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo -e "${BLUE}Creating skeleton files for remaining microservices...${NC}"

# Function to create main application class
create_main_app() {
    local service=$1
    local port=$2
    local package=$(echo $service | tr '-' '')
    local classname=$(echo $service | sed 's/-//g' | sed 's/\b\(.\)/\u\1/g')

    cat > "${BASE_DIR}/${service}-service/src/main/java/com/jobportal/${package}/${classname}ServiceApplication.java" <<EOF
package com.jobportal.${package};

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class ${classname}ServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(${classname}ServiceApplication.class, args);
    }
}
EOF
    echo -e "${GREEN}✓ Created ${classname}ServiceApplication.java${NC}"
}

# Function to create build.gradle
create_build_gradle() {
    local service=$1

    cat > "${BASE_DIR}/${service}-service/build.gradle" <<'EOF'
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
EOF
    echo -e "${GREEN}✓ Created build.gradle${NC}"
}

# Function to create application.yml
create_application_yml() {
    local service=$1
    local port=$2
    local dbname="${service//-/_}_db"

    cat > "${BASE_DIR}/${service}-service/src/main/resources/application.yml" <<EOF
server:
  port: ${port}

spring:
  application:
    name: ${service}-service
  datasource:
    url: jdbc:postgresql://localhost:5432/${dbname}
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
EOF
    echo -e "${GREEN}✓ Created application.yml${NC}"
}

# Function to create Dockerfile
create_dockerfile() {
    local service=$1
    local port=$2

    cat > "${BASE_DIR}/${service}-service/Dockerfile" <<EOF
FROM eclipse-temurin:17-jdk-alpine
WORKDIR /app
COPY build/libs/*.jar app.jar
EXPOSE ${port}
ENTRYPOINT ["java", "-jar", "app.jar"]
EOF
    echo -e "${GREEN}✓ Created Dockerfile${NC}"
}

# Function to create SecurityConfig
create_security_config() {
    local service=$1
    local package=$(echo $service | tr '-' '')

    cat > "${BASE_DIR}/${service}-service/src/main/java/com/jobportal/${package}/config/SecurityConfig.java" <<EOF
package com.jobportal.${package}.config;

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
EOF
    echo -e "${GREEN}✓ Created SecurityConfig.java${NC}"
}

# Function to create GlobalExceptionHandler
create_exception_handler() {
    local service=$1
    local package=$(echo $service | tr '-' '')

    cat > "${BASE_DIR}/${service}-service/src/main/java/com/jobportal/${package}/exception/GlobalExceptionHandler.java" <<EOF
package com.jobportal.${package}.exception;

import com.jobportal.common.dto.ApiResponse;
import com.jobportal.common.exception.BadRequestException;
import com.jobportal.common.exception.NotFoundException;
import com.jobportal.common.exception.UnauthorizedException;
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

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ApiResponse<Void>> handleUnauthorized(UnauthorizedException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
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
EOF
    echo -e "${GREEN}✓ Created GlobalExceptionHandler.java${NC}"
}

# Create placeholder migration file
create_migration_placeholder() {
    local service=$1

    cat > "${BASE_DIR}/${service}-service/src/main/resources/db/migration/V1__init_schema.sql" <<EOF
-- ${service} service database schema
-- TODO: Add table definitions based on ARCHITECTURE.md section 3
EOF
    echo -e "${GREEN}✓ Created V1__init_schema.sql placeholder${NC}"
}

# Service definitions: name port
services=(
    "resume:8084"
    "company:8085"
    "job:8086"
    "application:8087"
    "search:8088"
    "saved-items:8089"
    "notification:8090"
    "analytics:8091"
    "admin:8092"
)

# Create files for each service
for service_def in "${services[@]}"; do
    IFS=':' read -r service port <<< "$service_def"
    echo -e "\n${BLUE}Creating files for ${service}-service (port ${port})...${NC}"

    create_main_app "$service" "$port"
    create_build_gradle "$service"
    create_application_yml "$service" "$port"
    create_dockerfile "$service" "$port"
    create_security_config "$service"
    create_exception_handler "$service"
    create_migration_placeholder "$service"

    echo -e "${GREEN}✓ ${service}-service skeleton created!${NC}"
done

echo -e "\n${BLUE}═══════════════════════════════════════════════════════${NC}"
echo -e "${GREEN}✓ All service skeletons created successfully!${NC}"
echo -e "${BLUE}═══════════════════════════════════════════════════════${NC}"
echo ""
echo "Next steps:"
echo "1. Review MICROSERVICES_IMPLEMENTATION_GUIDE.md for detailed implementation instructions"
echo "2. Review SERVICES_CREATION_SUMMARY.md for service-specific requirements"
echo "3. Implement entities, repositories, services, and controllers for each service"
echo "4. Complete Flyway migrations based on ARCHITECTURE.md section 3"
echo "5. Test each service individually before integration"
echo ""
echo -e "${BLUE}Services ready for implementation:${NC}"
echo "  - resume-service (Port 8084)"
echo "  - company-service (Port 8085)"
echo "  - job-service (Port 8086)"
echo "  - application-service (Port 8087)"
echo "  - search-service (Port 8088)"
echo "  - saved-items-service (Port 8089)"
echo "  - notification-service (Port 8090)"
echo "  - analytics-service (Port 8091)"
echo "  - admin-service (Port 8092)"
EOF

chmod +x "/Users/rohan/Documents/old laptop data/vishwajit/Microservices Job portal/CREATE_REMAINING_SERVICES.sh"
