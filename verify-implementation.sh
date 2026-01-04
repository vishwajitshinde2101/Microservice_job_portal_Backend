#!/bin/bash

# Verification Script for Job Portal Microservices
# Checks if all services are properly implemented

echo "🔍 VERIFYING JOB PORTAL MICROSERVICES IMPLEMENTATION"
echo "=================================================="
echo ""

# Colors
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Counters
total_services=0
complete_services=0
missing_files=0

# Function to check service implementation
check_service() {
    local service_name=$1
    local service_path=$2
    local expected_files=$3

    total_services=$((total_services + 1))
    echo "Checking: $service_name"

    if [ -d "$service_path" ]; then
        # Check for key files
        local has_application=false
        local has_controller=false
        local has_service=false
        local has_repository=false
        local has_migration=false

        # Find main application file
        if find "$service_path" -name "*Application.java" | grep -q .; then
            has_application=true
        fi

        # Find controller
        if find "$service_path/src/main/java" -path "*/controller/*" -name "*.java" 2>/dev/null | grep -q .; then
            has_controller=true
        fi

        # Find service
        if find "$service_path/src/main/java" -path "*/service/*" -name "*.java" 2>/dev/null | grep -q .; then
            has_service=true
        fi

        # Find repository
        if find "$service_path/src/main/java" -path "*/repository/*" -name "*.java" 2>/dev/null | grep -q .; then
            has_repository=true
        fi

        # Find migration
        if [ -f "$service_path/src/main/resources/db/migration/V1__init_schema.sql" ]; then
            has_migration=true
        fi

        # Calculate completeness
        local score=0
        [ "$has_application" = true ] && score=$((score + 1))
        [ "$has_controller" = true ] && score=$((score + 1))
        [ "$has_service" = true ] && score=$((score + 1))
        [ "$has_repository" = true ] && score=$((score + 1))
        [ "$has_migration" = true ] && score=$((score + 1))

        if [ $score -eq 5 ]; then
            echo -e "  ${GREEN}✅ COMPLETE${NC} (Application: ✓, Controller: ✓, Service: ✓, Repository: ✓, Migration: ✓)"
            complete_services=$((complete_services + 1))
        elif [ $score -ge 3 ]; then
            echo -e "  ${YELLOW}⚠️  PARTIAL${NC} (Score: $score/5)"
            [ "$has_application" = false ] && echo "    - Missing: Application class"
            [ "$has_controller" = false ] && echo "    - Missing: Controller"
            [ "$has_service" = false ] && echo "    - Missing: Service layer"
            [ "$has_repository" = false ] && echo "    - Missing: Repository"
            [ "$has_migration" = false ] && echo "    - Missing: Database migration"
        else
            echo -e "  ${RED}❌ INCOMPLETE${NC} (Score: $score/5)"
            missing_files=$((missing_files + 1))
        fi
    else
        echo -e "  ${RED}❌ NOT FOUND${NC} - Directory does not exist"
        missing_files=$((missing_files + 1))
    fi
    echo ""
}

# Base path
BASE_PATH="."

echo "📁 INFRASTRUCTURE SERVICES"
echo "-------------------------"
check_service "Eureka Server" "$BASE_PATH/infrastructure/eureka-server" 4
check_service "Config Server" "$BASE_PATH/infrastructure/config-server" 4
check_service "API Gateway" "$BASE_PATH/infrastructure/api-gateway" 5

echo "📁 CORE SERVICES"
echo "----------------"
check_service "Auth Service" "$BASE_PATH/services/auth-service" 15
check_service "User Service" "$BASE_PATH/services/user-service" 24
check_service "Profile Service" "$BASE_PATH/services/profile-service" 26

echo "📁 DOMAIN SERVICES"
echo "------------------"
check_service "Company Service" "$BASE_PATH/services/company-service" 19
check_service "Job Service" "$BASE_PATH/services/job-service" 18
check_service "Resume Service" "$BASE_PATH/services/resume-service" 13
check_service "Application Service" "$BASE_PATH/services/application-service" 17
check_service "Search Service" "$BASE_PATH/services/search-service" 12
check_service "Saved Items Service" "$BASE_PATH/services/saved-items-service" 12
check_service "Notification Service" "$BASE_PATH/services/notification-service" 10
check_service "Analytics Service" "$BASE_PATH/services/analytics-service" 12
check_service "Admin Service" "$BASE_PATH/services/admin-service" 12

echo ""
echo "=================================================="
echo "📊 VERIFICATION SUMMARY"
echo "=================================================="
echo ""
echo "Total Services Checked: $total_services"
echo -e "Complete Services: ${GREEN}$complete_services${NC}"
echo -e "Incomplete Services: ${RED}$missing_files${NC}"
echo ""

# Check other important files
echo "📋 CHECKING PROJECT FILES"
echo "-------------------------"

check_file() {
    local file_path=$1
    local file_name=$2

    if [ -f "$file_path" ]; then
        echo -e "${GREEN}✅${NC} $file_name"
    else
        echo -e "${RED}❌${NC} $file_name - NOT FOUND"
    fi
}

check_file "settings.gradle" "settings.gradle"
check_file "build.gradle" "build.gradle"
check_file "docker-compose.yml" "docker-compose.yml"
check_file "init-databases.sql" "init-databases.sql"
check_file "ARCHITECTURE.md" "ARCHITECTURE.md"
check_file "DEPLOYMENT_GUIDE.md" "DEPLOYMENT_GUIDE.md"
check_file "README.md" "README.md"
check_file "FINAL_PROJECT_STATUS.md" "FINAL_PROJECT_STATUS.md"

echo ""
echo "=================================================="

# Final verdict
if [ $complete_services -eq $total_services ]; then
    echo -e "${GREEN}🎉 SUCCESS! All $total_services services are COMPLETE!${NC}"
    echo ""
    echo "✅ You are ready to:"
    echo "   1. Build the project: ./gradlew clean build -x test"
    echo "   2. Start services: docker-compose up -d"
    echo "   3. Check Eureka: http://localhost:8761"
    echo "   4. Test APIs via Swagger UIs"
    echo ""
    exit 0
elif [ $complete_services -ge $((total_services * 8 / 10)) ]; then
    echo -e "${YELLOW}⚠️  MOSTLY COMPLETE: $complete_services/$total_services services ready${NC}"
    echo ""
    echo "Complete the remaining services to achieve 100% implementation."
    echo ""
    exit 1
else
    echo -e "${RED}❌ INCOMPLETE: Only $complete_services/$total_services services are complete${NC}"
    echo ""
    echo "Please implement the missing services before proceeding."
    echo ""
    exit 1
fi
