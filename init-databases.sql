-- Initialize all databases for microservices
-- This script runs automatically when PostgreSQL container starts

CREATE DATABASE auth_db;
CREATE DATABASE user_db;
CREATE DATABASE profile_db;
CREATE DATABASE resume_db;
CREATE DATABASE company_db;
CREATE DATABASE job_db;
CREATE DATABASE application_db;
CREATE DATABASE search_db;
CREATE DATABASE saved_items_db;
CREATE DATABASE notification_db;
CREATE DATABASE analytics_db;
CREATE DATABASE admin_db;

-- Grant privileges (optional, but good practice)
GRANT ALL PRIVILEGES ON DATABASE auth_db TO postgres;
GRANT ALL PRIVILEGES ON DATABASE user_db TO postgres;
GRANT ALL PRIVILEGES ON DATABASE profile_db TO postgres;
GRANT ALL PRIVILEGES ON DATABASE resume_db TO postgres;
GRANT ALL PRIVILEGES ON DATABASE company_db TO postgres;
GRANT ALL PRIVILEGES ON DATABASE job_db TO postgres;
GRANT ALL PRIVILEGES ON DATABASE application_db TO postgres;
GRANT ALL PRIVILEGES ON DATABASE search_db TO postgres;
GRANT ALL PRIVILEGES ON DATABASE saved_items_db TO postgres;
GRANT ALL PRIVILEGES ON DATABASE notification_db TO postgres;
GRANT ALL PRIVILEGES ON DATABASE analytics_db TO postgres;
GRANT ALL PRIVILEGES ON DATABASE admin_db TO postgres;
