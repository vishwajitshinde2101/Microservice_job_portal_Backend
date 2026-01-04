# JOB PORTAL MICROSERVICES ARCHITECTURE
## Production-Grade | Interview-Ready | Naukri-Like System

---

## 1. MICROSERVICES BREAKDOWN (12 Services)

### 1.1 AUTH-SERVICE
**Responsibility:**
- JWT token generation and validation
- Refresh token management
- Password reset token generation
- OAuth2 integration readiness
- Token blacklisting (logout)

**Business Justification:**
Security is cross-cutting. Centralizing auth prevents token inconsistency, enables token revocation, and provides single point for security upgrades.

**What MUST NOT be here:**
- User profile data
- Role-based business logic
- User registration (that's User Service)
- Password storage (User Service stores, Auth validates)

---

### 1.2 USER-SERVICE
**Responsibility:**
- User registration (job seeker + employer)
- User account management (email, password, account status)
- Role assignment (JOBSEEKER, EMPLOYER, ADMIN)
- Account verification (email verification)
- User credentials storage

**Business Justification:**
Core identity management. Owns the "who" in the system. Auth service delegates to this for credential validation.

**What MUST NOT be here:**
- Detailed job seeker profile (Profile Service)
- Company info (Company Service)
- Resumes (Resume Service)
- JWT generation logic

---

### 1.3 PROFILE-SERVICE
**Responsibility:**
- Job seeker detailed profiles
- Skills, certifications, experience, education
- Portfolio links
- Career preferences (expected salary, location, job type)
- Profile visibility settings

**Business Justification:**
Profiles are complex, change frequently, and are read-heavy (for employer searches). Needs independent scaling and caching strategy.

**What MUST NOT be here:**
- Resume files (Resume Service)
- User credentials (User Service)
- Job applications (Application Service)
- Saved jobs (Saved Items Service)

---

### 1.4 RESUME-SERVICE
**Responsibility:**
- Resume upload (PDF, DOC, DOCX)
- Resume parsing (extract text for Elasticsearch)
- Multiple resume versions per user
- Resume download/preview
- File storage integration (S3/MinIO)

**Business Justification:**
File handling has different scaling needs. Resume parsing is CPU-intensive. Storage costs need separate monitoring.

**What MUST NOT be here:**
- Profile structured data (Profile Service)
- Job applications (Application Service)
- Search indexing logic (Search Service consumes events)

---

### 1.5 COMPANY-SERVICE
**Responsibility:**
- Company profile creation/management
- Company verification workflow
- Company admin user mapping
- Company branding (logo, description, culture, perks)
- Company employee count, industry, headquarters

**Business Justification:**
Company data is managed by employers, has approval workflows, and is referenced by jobs. Isolation prevents job-posting-time coupling.

**What MUST NOT be here:**
- Job postings (Job Service)
- Employer user accounts (User Service)
- Company review/ratings (could be Analytics or separate service)

---

### 1.6 JOB-SERVICE
**Responsibility:**
- Job posting creation/update/deletion
- Job status lifecycle (DRAFT, ACTIVE, PAUSED, CLOSED, EXPIRED)
- Job details (title, description, requirements, salary range)
- Job metadata (remote, experience level, employment type)
- Job expiry scheduling

**Business Justification:**
Jobs are the core inventory. High read/write volume. Needs aggressive caching and separate scaling from applications.

**What MUST NOT be here:**
- Applications to jobs (Application Service)
- Search functionality (Search Service)
- Company details (Company Service)
- Saved jobs (Saved Items Service)

---

### 1.7 APPLICATION-SERVICE
**Responsibility:**
- Job application submission
- Application status tracking (APPLIED, VIEWED, SHORTLISTED, REJECTED, HIRED)
- Withdraw application
- Application timeline/history
- Prevent duplicate applications
- Interview scheduling metadata

**Business Justification:**
Applications are transactional, have complex state machines, and involve both job seeker and employer workflows. High write volume during peak hiring seasons.

**What MUST NOT be here:**
- Job details (fetch from Job Service)
- Resume content (fetch from Resume Service)
- Notification sending (Notification Service)
- Candidate recommendations (use Analytics)

---

### 1.8 SEARCH-SERVICE
**Responsibility:**
- Elasticsearch integration
- Job search (by skills, location, salary, company, experience)
- Candidate search (for employers)
- Autocomplete suggestions
- Search filters and facets
- Index management (refresh, reindex)

**Business Justification:**
Search is specialized, needs Elasticsearch expertise, and has different scaling characteristics. Can't use relational DB for full-text search at scale.

**What MUST NOT be here:**
- Job data persistence (Job Service owns)
- Profile data persistence (Profile Service owns)
- Data writes (consumes Kafka events to sync index)
- Business logic beyond search ranking

---

### 1.9 SAVED-ITEMS-SERVICE
**Responsibility:**
- Save/unsave jobs (for job seekers)
- Save/unsave candidates (for employers)
- Saved searches
- Manage saved collections/folders
- Fetch saved items with pagination

**Business Justification:**
Bookmarking is user-facing, high-read, low-consistency requirement. Can use NoSQL (though we're using Postgres). Isolation prevents profile/job service bloat.

**What MUST NOT be here:**
- Actual job/profile data (store only IDs, fetch from respective services)
- Recommendations (Analytics Service)
- Application status (Application Service)

---

### 1.10 NOTIFICATION-SERVICE
**Responsibility:**
- Email notifications (application updates, job alerts)
- SMS notifications
- Push notifications (web push, mobile)
- Notification preferences management
- Template management
- Notification delivery tracking

**Business Justification:**
Notifications are async, can fail, need retry logic, and have external dependencies (SMTP, SMS gateway). Must not block main flows.

**What MUST NOT be here:**
- Business logic about when to notify (other services publish events)
- User email storage (User Service)
- Application status logic (Application Service)

---

### 1.11 ANALYTICS-SERVICE
**Responsibility:**
- Event ingestion (job views, profile views, application events)
- Aggregated metrics (jobs posted per day, application rates)
- Employer dashboard analytics
- Job seeker activity tracking
- Data for ML models (job recommendations, salary trends)
- Audit logs

**Business Justification:**
Analytics is write-heavy, eventually consistent, and used for reporting/ML. Needs time-series optimization and can't slow down transactional services.

**What MUST NOT be here:**
- Real-time critical business logic
- Transactional data (applications, jobs)
- Notification sending (Notification Service)

---

### 1.12 ADMIN-SERVICE
**Responsibility:**
- Content moderation (flag inappropriate jobs/profiles)
- User/company/job suspension/ban
- Reported content review workflow
- System configuration (feature flags, maintenance mode)
- Admin user role management
- Compliance (GDPR data export/delete)

**Business Justification:**
Admin actions are privileged, low-frequency, and need audit trails. Isolation prevents accidental exposure of admin APIs and enables stricter security.

**What MUST NOT be here:**
- Regular CRUD for jobs/profiles (respective services)
- Analytics/reports (Analytics Service)
- Business workflows (those belong to domain services)

---

## 2. SERVICE INTERACTION FLOWS

### 2.1 Job Posting Flow (Employer Creates Job)

```
EMPLOYER → API GATEWAY → JOB-SERVICE
                            ↓
                    [Validate company_id with COMPANY-SERVICE via REST]
                            ↓
                    [Save job to DB (status: DRAFT)]
                            ↓
                    [Publish KAFKA event: job.created]
                            ↓
              ┌─────────────┴─────────────┐
              ↓                           ↓
    SEARCH-SERVICE                 ANALYTICS-SERVICE
    [Index job in ES]             [Track job posting metrics]
              ↓
    NOTIFICATION-SERVICE
    [Notify matching job seekers with saved searches]
```

**Flow Steps:**
1. Employer calls `POST /api/jobs` via API Gateway
2. API Gateway validates JWT, routes to Job Service
3. Job Service validates `company_id` by calling `GET /api/companies/{id}` (Company Service)
4. Job Service saves job (status: DRAFT)
5. Employer updates job and publishes (status: ACTIVE)
6. Job Service publishes `job.published` event to Kafka
7. Search Service consumes event, indexes job in Elasticsearch
8. Analytics Service consumes event, tracks metrics
9. Notification Service fetches users with matching saved searches, sends alerts

---

### 2.2 Job Search Flow (Job Seeker Searches Jobs)

```
JOB SEEKER → API GATEWAY → SEARCH-SERVICE
                               ↓
                    [Query Elasticsearch with filters]
                               ↓
                    [Return job IDs + snippets]
                               ↓
                    [Optionally fetch full job details from JOB-SERVICE]
                               ↓
                    [Publish KAFKA event: job.searched]
                               ↓
                        ANALYTICS-SERVICE
                        [Track search terms, filters used]
```

**Flow Steps:**
1. Job Seeker calls `GET /api/search/jobs?q=Java&location=Bangalore&salary_min=1000000`
2. API Gateway routes to Search Service
3. Search Service queries Elasticsearch
4. Search Service returns paginated results with job IDs and highlights
5. (Optional) Frontend calls Job Service to enrich data
6. Search Service publishes `job.searched` event asynchronously
7. Analytics Service tracks popular search terms

---

### 2.3 Job Apply Flow (Job Seeker Applies for Job)

```
JOB SEEKER → API GATEWAY → APPLICATION-SERVICE
                               ↓
              [Check duplicate application in DB]
                               ↓
              [Validate job exists: JOB-SERVICE REST call]
                               ↓
              [Validate resume exists: RESUME-SERVICE REST call]
                               ↓
              [Create application record (status: APPLIED)]
                               ↓
              [Publish KAFKA event: application.submitted]
                               ↓
        ┌──────────┴────────────┬─────────────────┐
        ↓                       ↓                 ↓
NOTIFICATION-SERVICE    ANALYTICS-SERVICE    JOB-SERVICE
[Email employer]        [Track application]  [Increment applicant_count cache]
        ↓
[Email job seeker confirmation]
```

**Flow Steps:**
1. Job Seeker calls `POST /api/applications` with `{job_id, resume_id, cover_letter}`
2. API Gateway routes to Application Service
3. Application Service checks if user already applied (DB query)
4. Application Service validates job exists and is ACTIVE (REST call to Job Service)
5. Application Service validates resume belongs to user (REST call to Resume Service)
6. Application Service saves application
7. Application Service publishes `application.submitted` event
8. Notification Service sends email to employer and confirmation to job seeker
9. Analytics Service tracks application metrics
10. Job Service updates applicant count (cache invalidation)

---

### 2.4 Admin Moderation Flow (Admin Flags Job as Spam)

```
ADMIN → API GATEWAY → ADMIN-SERVICE
                          ↓
          [Validate admin role from JWT]
                          ↓
          [Create moderation record]
                          ↓
          [Call JOB-SERVICE: PATCH /jobs/{id}/status → SUSPENDED]
                          ↓
          [Publish KAFKA event: job.suspended]
                          ↓
        ┌─────────────────┴─────────────────┐
        ↓                                   ↓
SEARCH-SERVICE                      NOTIFICATION-SERVICE
[Remove job from ES index]          [Email employer about suspension]
```

**Flow Steps:**
1. Admin calls `POST /api/admin/moderate/job/{id}` with reason
2. API Gateway validates admin role from JWT
3. Admin Service logs moderation action
4. Admin Service calls Job Service to update status to SUSPENDED
5. Job Service publishes `job.suspended` event
6. Search Service removes job from index
7. Notification Service emails employer with reason and appeal process

---

## 3. DATABASE DESIGN (PER SERVICE)

### 3.1 AUTH-SERVICE (Database: auth_db)

**Tables:**

```sql
refresh_tokens
- id (PK)
- user_id (FK → user-service)
- token_hash
- expires_at
- created_at
- revoked (boolean)

blacklisted_tokens
- id (PK)
- token_hash
- blacklisted_at
- expires_at
```

**Notes:**
- Stores only refresh tokens (access tokens are stateless JWT)
- Blacklist table for logout/force expiry

---

### 3.2 USER-SERVICE (Database: user_db)

**Tables:**

```sql
users
- id (PK, UUID)
- email (unique)
- password_hash
- role (JOBSEEKER, EMPLOYER, ADMIN)
- account_status (ACTIVE, SUSPENDED, DELETED)
- email_verified (boolean)
- created_at
- updated_at

email_verification_tokens
- id (PK)
- user_id (FK)
- token
- expires_at
- used (boolean)

password_reset_tokens
- id (PK)
- user_id (FK)
- token
- expires_at
- used (boolean)
```

**Important Fields:**
- `role`: Single role per user (simplifies JWT claims)
- `account_status`: Admin can suspend users

---

### 3.3 PROFILE-SERVICE (Database: profile_db)

**Tables:**

```sql
job_seeker_profiles
- id (PK)
- user_id (FK → user-service, unique)
- full_name
- headline
- summary
- current_location
- preferred_locations (JSONB array)
- current_salary
- expected_salary
- notice_period_days
- profile_visibility (PUBLIC, PRIVATE, EMPLOYER_ONLY)
- created_at
- updated_at

experiences
- id (PK)
- profile_id (FK)
- company_name
- title
- start_date
- end_date (nullable)
- currently_working (boolean)
- description

educations
- id (PK)
- profile_id (FK)
- institution
- degree
- field_of_study
- start_year
- end_year
- grade

skills
- id (PK)
- profile_id (FK)
- skill_name
- proficiency_level (BEGINNER, INTERMEDIATE, EXPERT)

certifications
- id (PK)
- profile_id (FK)
- name
- issuing_organization
- issue_date
- expiry_date
- credential_url
```

**Important Indexes:**
- Index on `user_id` for fast lookup
- GIN index on `preferred_locations` for JSONB queries

---

### 3.4 RESUME-SERVICE (Database: resume_db)

**Tables:**

```sql
resumes
- id (PK, UUID)
- user_id (FK → user-service)
- file_name
- file_size
- file_type (PDF, DOC, DOCX)
- storage_path (S3/MinIO path)
- parsed_text (for Elasticsearch)
- is_primary (boolean)
- uploaded_at
- updated_at
```

**Important Fields:**
- `parsed_text`: Extracted via Apache Tika or similar
- `is_primary`: User's default resume for quick apply

---

### 3.5 COMPANY-SERVICE (Database: company_db)

**Tables:**

```sql
companies
- id (PK, UUID)
- name
- slug (unique, URL-friendly)
- description
- logo_url
- website
- industry
- company_size (1-10, 11-50, 51-200, 201-500, 500+)
- headquarters_location
- founded_year
- status (PENDING_VERIFICATION, VERIFIED, SUSPENDED)
- created_at
- updated_at

company_admins
- id (PK)
- company_id (FK)
- user_id (FK → user-service)
- role (OWNER, ADMIN, RECRUITER)
- added_at
```

**Important Fields:**
- `status`: Prevents unverified companies from posting jobs
- `company_admins`: Multiple users can manage one company

---

### 3.6 JOB-SERVICE (Database: job_db)

**Tables:**

```sql
jobs
- id (PK, UUID)
- company_id (FK → company-service)
- posted_by_user_id (FK → user-service)
- title
- description
- requirements
- responsibilities
- salary_min
- salary_max
- salary_currency (INR, USD, etc.)
- location
- remote_policy (OFFICE, REMOTE, HYBRID)
- employment_type (FULL_TIME, PART_TIME, CONTRACT, INTERNSHIP)
- experience_min_years
- experience_max_years
- status (DRAFT, ACTIVE, PAUSED, CLOSED, EXPIRED, SUSPENDED)
- applicant_count (denormalized for performance)
- views_count (denormalized)
- posted_at
- expires_at
- created_at
- updated_at

job_skills
- id (PK)
- job_id (FK)
- skill_name
- is_mandatory (boolean)
```

**Important Indexes:**
- Index on `status` + `expires_at` for cron jobs
- Index on `company_id` for employer dashboard

---

### 3.7 APPLICATION-SERVICE (Database: application_db)

**Tables:**

```sql
applications
- id (PK, UUID)
- job_id (FK → job-service)
- applicant_user_id (FK → user-service)
- resume_id (FK → resume-service)
- cover_letter
- status (APPLIED, VIEWED, SHORTLISTED, REJECTED, HIRED, WITHDRAWN)
- applied_at
- updated_at

application_status_history
- id (PK)
- application_id (FK)
- old_status
- new_status
- changed_by_user_id
- changed_at
- notes
```

**Important Constraints:**
- Unique constraint on `(job_id, applicant_user_id)` to prevent duplicates

---

### 3.8 SEARCH-SERVICE (Database: search_db + Elasticsearch)

**Postgres Tables (minimal):**

```sql
search_queries_log
- id (PK)
- user_id (nullable)
- query_text
- filters (JSONB)
- results_count
- searched_at
```

**Elasticsearch Indexes:**

```json
// Index: jobs
{
  "id": "uuid",
  "title": "text",
  "description": "text",
  "company_name": "keyword",
  "location": "keyword",
  "remote_policy": "keyword",
  "skills": ["keyword"],
  "salary_min": "integer",
  "salary_max": "integer",
  "experience_min_years": "integer",
  "posted_at": "date",
  "status": "keyword"
}

// Index: profiles
{
  "user_id": "uuid",
  "full_name": "text",
  "headline": "text",
  "skills": ["keyword"],
  "current_location": "keyword",
  "experience_years": "integer",
  "expected_salary": "integer",
  "resume_text": "text"
}
```

---

### 3.9 SAVED-ITEMS-SERVICE (Database: saved_items_db)

**Tables:**

```sql
saved_jobs
- id (PK)
- user_id (FK → user-service)
- job_id (FK → job-service)
- saved_at

saved_candidates
- id (PK)
- user_id (FK → user-service, employer)
- candidate_user_id (FK → user-service, job seeker)
- notes
- saved_at

saved_searches
- id (PK)
- user_id (FK → user-service)
- search_name
- search_query (JSONB)
- email_alerts_enabled (boolean)
- created_at
```

**Important Constraints:**
- Unique on `(user_id, job_id)` for saved_jobs
- Unique on `(user_id, candidate_user_id)` for saved_candidates

---

### 3.10 NOTIFICATION-SERVICE (Database: notification_db)

**Tables:**

```sql
notifications
- id (PK)
- user_id (FK → user-service)
- type (EMAIL, SMS, PUSH)
- template_code
- payload (JSONB)
- status (PENDING, SENT, FAILED)
- sent_at
- created_at

notification_preferences
- id (PK)
- user_id (FK, unique)
- email_enabled (boolean)
- sms_enabled (boolean)
- push_enabled (boolean)
- job_alerts (boolean)
- application_updates (boolean)
- marketing_emails (boolean)
```

**Important Fields:**
- `template_code`: Links to email/SMS templates
- `payload`: Dynamic data for template rendering

---

### 3.11 ANALYTICS-SERVICE (Database: analytics_db)

**Tables:**

```sql
job_view_events
- id (PK)
- job_id (FK → job-service)
- user_id (FK → user-service, nullable)
- viewed_at
- source (SEARCH, DIRECT_LINK, RECOMMENDATION)

profile_view_events
- id (PK)
- profile_user_id (FK → user-service)
- viewed_by_user_id (FK → user-service)
- viewed_at

application_metrics
- id (PK)
- job_id (FK)
- date
- total_applications
- avg_time_to_apply_minutes

aggregated_stats
- id (PK)
- metric_name
- dimension (company_id, user_id, etc.)
- dimension_value
- metric_value
- period (DAILY, WEEKLY, MONTHLY)
- date
```

**Notes:**
- Time-series data, partition by date
- Eventually consistent, can tolerate lag

---

### 3.12 ADMIN-SERVICE (Database: admin_db)

**Tables:**

```sql
moderation_actions
- id (PK)
- admin_user_id (FK → user-service)
- entity_type (JOB, PROFILE, COMPANY, USER)
- entity_id (UUID)
- action (SUSPEND, DELETE, APPROVE, FLAG)
- reason
- notes
- created_at

reported_content
- id (PK)
- reporter_user_id (FK → user-service)
- entity_type
- entity_id
- report_reason
- status (PENDING, REVIEWED, RESOLVED)
- reviewed_by_admin_id (FK → user-service, nullable)
- reviewed_at
- created_at

system_config
- key (PK)
- value (JSONB)
- updated_at
- updated_by_admin_id
```

---

## 4. API CONTRACTS

### 4.1 AUTH-SERVICE

| Endpoint | Method | Purpose | Access |
|----------|--------|---------|--------|
| `/api/auth/login` | POST | Generate JWT + refresh token | PUBLIC |
| `/api/auth/refresh` | POST | Get new access token using refresh token | PUBLIC |
| `/api/auth/logout` | POST | Blacklist refresh token | AUTHENTICATED |
| `/api/auth/validate` | POST | Validate JWT (internal use by API Gateway) | INTERNAL |

---

### 4.2 USER-SERVICE

| Endpoint | Method | Purpose | Access |
|----------|--------|---------|--------|
| `/api/users/register` | POST | Create new user | PUBLIC |
| `/api/users/me` | GET | Get current user details | AUTHENTICATED |
| `/api/users/{id}` | GET | Get user by ID | INTERNAL |
| `/api/users/me` | PATCH | Update email/password | AUTHENTICATED |
| `/api/users/verify-email` | POST | Verify email with token | PUBLIC |
| `/api/users/forgot-password` | POST | Request password reset | PUBLIC |
| `/api/users/reset-password` | POST | Reset password with token | PUBLIC |

---

### 4.3 PROFILE-SERVICE

| Endpoint | Method | Purpose | Access |
|----------|--------|---------|--------|
| `/api/profiles/me` | GET | Get my profile | JOBSEEKER |
| `/api/profiles/me` | PUT | Update profile | JOBSEEKER |
| `/api/profiles/{userId}` | GET | Get profile by user ID | EMPLOYER/INTERNAL |
| `/api/profiles/me/experiences` | POST | Add experience | JOBSEEKER |
| `/api/profiles/me/experiences/{id}` | PUT/DELETE | Update/delete experience | JOBSEEKER |
| `/api/profiles/me/educations` | POST | Add education | JOBSEEKER |
| `/api/profiles/me/skills` | POST | Add skill | JOBSEEKER |

---

### 4.4 RESUME-SERVICE

| Endpoint | Method | Purpose | Access |
|----------|--------|---------|--------|
| `/api/resumes` | POST | Upload resume (multipart/form-data) | JOBSEEKER |
| `/api/resumes` | GET | List my resumes | JOBSEEKER |
| `/api/resumes/{id}` | GET | Download resume | JOBSEEKER/EMPLOYER |
| `/api/resumes/{id}` | DELETE | Delete resume | JOBSEEKER |
| `/api/resumes/{id}/primary` | PATCH | Mark as primary | JOBSEEKER |

---

### 4.5 COMPANY-SERVICE

| Endpoint | Method | Purpose | Access |
|----------|--------|---------|--------|
| `/api/companies` | POST | Create company | EMPLOYER |
| `/api/companies/{id}` | GET | Get company details | PUBLIC |
| `/api/companies/{id}` | PUT | Update company | EMPLOYER (admin of company) |
| `/api/companies/{id}/admins` | POST | Add company admin | EMPLOYER (owner) |
| `/api/companies/my` | GET | Get my companies | EMPLOYER |

---

### 4.6 JOB-SERVICE

| Endpoint | Method | Purpose | Access |
|----------|--------|---------|--------|
| `/api/jobs` | POST | Create job | EMPLOYER |
| `/api/jobs/{id}` | GET | Get job details | PUBLIC |
| `/api/jobs/{id}` | PUT | Update job | EMPLOYER (owner) |
| `/api/jobs/{id}` | DELETE | Delete job | EMPLOYER (owner) |
| `/api/jobs/{id}/publish` | PATCH | Change status to ACTIVE | EMPLOYER |
| `/api/jobs/{id}/close` | PATCH | Change status to CLOSED | EMPLOYER |
| `/api/jobs/my` | GET | Get my posted jobs | EMPLOYER |

---

### 4.7 APPLICATION-SERVICE

| Endpoint | Method | Purpose | Access |
|----------|--------|---------|--------|
| `/api/applications` | POST | Apply for job | JOBSEEKER |
| `/api/applications/my` | GET | Get my applications | JOBSEEKER |
| `/api/applications/{id}` | GET | Get application details | JOBSEEKER/EMPLOYER |
| `/api/applications/{id}/withdraw` | PATCH | Withdraw application | JOBSEEKER |
| `/api/applications/{id}/status` | PATCH | Update application status | EMPLOYER |
| `/api/applications/job/{jobId}` | GET | Get applications for a job | EMPLOYER (owner) |

---

### 4.8 SEARCH-SERVICE

| Endpoint | Method | Purpose | Access |
|----------|--------|---------|--------|
| `/api/search/jobs` | GET | Search jobs | PUBLIC |
| `/api/search/candidates` | GET | Search candidates | EMPLOYER |
| `/api/search/autocomplete` | GET | Autocomplete suggestions | PUBLIC |
| `/api/search/reindex` | POST | Trigger reindex (admin) | ADMIN |

---

### 4.9 SAVED-ITEMS-SERVICE

| Endpoint | Method | Purpose | Access |
|----------|--------|---------|--------|
| `/api/saved/jobs` | POST | Save a job | JOBSEEKER |
| `/api/saved/jobs` | GET | Get saved jobs | JOBSEEKER |
| `/api/saved/jobs/{jobId}` | DELETE | Unsave job | JOBSEEKER |
| `/api/saved/candidates` | POST | Save a candidate | EMPLOYER |
| `/api/saved/candidates` | GET | Get saved candidates | EMPLOYER |
| `/api/saved/searches` | POST | Save search query | JOBSEEKER |

---

### 4.10 NOTIFICATION-SERVICE

| Endpoint | Method | Purpose | Access |
|----------|--------|---------|--------|
| `/api/notifications/preferences` | GET | Get preferences | AUTHENTICATED |
| `/api/notifications/preferences` | PUT | Update preferences | AUTHENTICATED |
| `/api/notifications/send` | POST | Trigger notification (internal) | INTERNAL |

---

### 4.11 ANALYTICS-SERVICE

| Endpoint | Method | Purpose | Access |
|----------|--------|---------|--------|
| `/api/analytics/track` | POST | Track event (internal) | INTERNAL |
| `/api/analytics/jobs/{jobId}/stats` | GET | Get job performance stats | EMPLOYER |
| `/api/analytics/dashboard` | GET | Get dashboard metrics | EMPLOYER/ADMIN |

---

### 4.12 ADMIN-SERVICE

| Endpoint | Method | Purpose | Access |
|----------|--------|---------|--------|
| `/api/admin/moderate/job/{jobId}` | POST | Suspend/approve job | ADMIN |
| `/api/admin/moderate/profile/{userId}` | POST | Suspend/approve profile | ADMIN |
| `/api/admin/reports` | GET | Get reported content | ADMIN |
| `/api/admin/reports/{id}/resolve` | PATCH | Mark report as resolved | ADMIN |
| `/api/admin/config` | GET | Get system config | ADMIN |
| `/api/admin/config` | PUT | Update system config | ADMIN |

---

## 5. EVENT-DRIVEN DESIGN (KAFKA)

### 5.1 Kafka Topics

| Topic Name | Producer | Consumer(s) | Payload |
|------------|----------|-------------|---------|
| `user.registered` | User Service | Notification Service | `{userId, email, role}` |
| `profile.created` | Profile Service | Search Service | `{userId, profileData}` |
| `profile.updated` | Profile Service | Search Service | `{userId, updatedFields}` |
| `resume.uploaded` | Resume Service | Search Service | `{userId, resumeId, parsedText}` |
| `job.created` | Job Service | Analytics Service | `{jobId, companyId, postedBy}` |
| `job.published` | Job Service | Search Service, Notification Service | `{jobId, jobData}` |
| `job.updated` | Job Service | Search Service | `{jobId, updatedFields}` |
| `job.suspended` | Admin Service | Search Service, Notification Service | `{jobId, reason}` |
| `application.submitted` | Application Service | Notification Service, Analytics Service, Job Service | `{applicationId, jobId, applicantId}` |
| `application.status_changed` | Application Service | Notification Service | `{applicationId, oldStatus, newStatus}` |
| `job.viewed` | Job Service | Analytics Service | `{jobId, userId, timestamp}` |
| `profile.viewed` | Profile Service | Analytics Service | `{profileUserId, viewedBy, timestamp}` |
| `job.searched` | Search Service | Analytics Service | `{query, filters, resultsCount, userId}` |

### 5.2 Why Async for Each Topic

**`user.registered` → Notification Service**
- **Why Async:** Welcome email should not block registration response. Email delivery can be slow/fail.

**`profile.created/updated` → Search Service**
- **Why Async:** Elasticsearch indexing is I/O heavy. Search can tolerate eventual consistency (profile updates don't need instant search visibility).

**`resume.uploaded` → Search Service**
- **Why Async:** Resume parsing and indexing are CPU-intensive. User should get immediate upload confirmation.

**`job.published` → Search Service, Notification Service**
- **Why Async:**
  - Search indexing doesn't need to block job posting
  - Sending alerts to thousands of matching job seekers takes time

**`application.submitted` → Notification Service, Analytics Service**
- **Why Async:**
  - Email sending (to employer and applicant) should not block application submission
  - Analytics tracking is not transactional

**`job.viewed` / `profile.viewed` → Analytics Service**
- **Why Async:** View tracking is high-volume, non-critical. Can't slow down page loads.

---

### 5.3 Event Schema Example (Avro/JSON)

```json
// Topic: job.published
{
  "eventId": "uuid",
  "eventType": "job.published",
  "timestamp": "ISO8601",
  "payload": {
    "jobId": "uuid",
    "companyId": "uuid",
    "title": "Senior Java Developer",
    "description": "...",
    "location": "Bangalore",
    "skills": ["Java", "Spring Boot", "Kafka"],
    "salaryMin": 2000000,
    "salaryMax": 3000000,
    "postedBy": "userId"
  }
}
```

---

## 6. FOLDER STRUCTURE

### 6.1 Root Project Structure

```
job-portal-microservices/
├── README.md
├── ARCHITECTURE.md
├── docker-compose.yml
├── settings.gradle
├── gradle/
│   └── wrapper/
├── gradlew
├── gradlew.bat
│
├── infrastructure/
│   ├── api-gateway/
│   ├── eureka-server/
│   └── config-server/
│
├── services/
│   ├── auth-service/
│   ├── user-service/
│   ├── profile-service/
│   ├── resume-service/
│   ├── company-service/
│   ├── job-service/
│   ├── application-service/
│   ├── search-service/
│   ├── saved-items-service/
│   ├── notification-service/
│   ├── analytics-service/
│   └── admin-service/
│
└── shared/
    └── common-lib/  (shared DTOs, exceptions, utilities)
```

---

### 6.2 Internal Structure of ONE Microservice (Example: JOB-SERVICE)

```
job-service/
├── build.gradle
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── jobportal/
│   │   │           └── job/
│   │   │               ├── JobServiceApplication.java
│   │   │               │
│   │   │               ├── config/
│   │   │               │   ├── SecurityConfig.java
│   │   │               │   ├── KafkaConfig.java
│   │   │               │   ├── SwaggerConfig.java
│   │   │               │   └── RestTemplateConfig.java
│   │   │               │
│   │   │               ├── controller/
│   │   │               │   └── JobController.java
│   │   │               │
│   │   │               ├── service/
│   │   │               │   ├── JobService.java
│   │   │               │   └── impl/
│   │   │               │       └── JobServiceImpl.java
│   │   │               │
│   │   │               ├── repository/
│   │   │               │   ├── JobRepository.java
│   │   │               │   └── JobSkillRepository.java
│   │   │               │
│   │   │               ├── entity/
│   │   │               │   ├── Job.java
│   │   │               │   └── JobSkill.java
│   │   │               │
│   │   │               ├── dto/
│   │   │               │   ├── request/
│   │   │               │   │   ├── CreateJobRequest.java
│   │   │               │   │   └── UpdateJobRequest.java
│   │   │               │   └── response/
│   │   │               │       ├── JobResponse.java
│   │   │               │       └── JobListResponse.java
│   │   │               │
│   │   │               ├── mapper/
│   │   │               │   └── JobMapper.java
│   │   │               │
│   │   │               ├── exception/
│   │   │               │   ├── GlobalExceptionHandler.java
│   │   │               │   ├── JobNotFoundException.java
│   │   │               │   └── UnauthorizedAccessException.java
│   │   │               │
│   │   │               ├── client/
│   │   │               │   └── CompanyServiceClient.java (Feign or RestTemplate)
│   │   │               │
│   │   │               ├── kafka/
│   │   │               │   ├── producer/
│   │   │               │   │   └── JobEventProducer.java
│   │   │               │   └── consumer/
│   │   │               │       └── ApplicationEventConsumer.java
│   │   │               │
│   │   │               ├── security/
│   │   │               │   ├── JwtAuthenticationFilter.java
│   │   │               │   └── JwtUtil.java
│   │   │               │
│   │   │               └── util/
│   │   │                   └── Constants.java
│   │   │
│   │   └── resources/
│   │       ├── application.yml
│   │       ├── application-dev.yml
│   │       ├── application-prod.yml
│   │       └── db/
│   │           └── migration/
│   │               └── V1__init_schema.sql (Flyway)
│   │
│   └── test/
│       └── java/
│           └── com/
│               └── jobportal/
│                   └── job/
│                       ├── controller/
│                       ├── service/
│                       └── repository/
└── Dockerfile
```

---

## 7. DEPLOYMENT & RUNNING

### 7.1 Prerequisites

```bash
- JDK 17+
- Gradle 8+
- Docker & Docker Compose
- 16GB RAM minimum (for running all services locally)
```

---

### 7.2 Step-by-Step Local Setup

**Step 1: Clone and Build**
```bash
cd job-portal-microservices
./gradlew clean build -x test
```

**Step 2: Start Infrastructure (Postgres, Kafka, Elasticsearch, Eureka)**
```bash
docker-compose up -d postgres kafka zookeeper elasticsearch redis
docker-compose up -d eureka-server config-server
```
Wait 30 seconds for Eureka to start.

**Step 3: Start Core Services**
```bash
docker-compose up -d user-service auth-service
```
Wait 20 seconds for registration.

**Step 4: Start Domain Services**
```bash
docker-compose up -d \
  profile-service \
  resume-service \
  company-service \
  job-service \
  application-service \
  search-service \
  saved-items-service \
  notification-service \
  analytics-service \
  admin-service
```

**Step 5: Start API Gateway**
```bash
docker-compose up -d api-gateway
```

**Step 6: Verify**
```bash
# Check Eureka dashboard
http://localhost:8761

# Check API Gateway health
curl http://localhost:8080/actuator/health

# Swagger docs (via Gateway)
http://localhost:8080/api/jobs/swagger-ui.html
```

---

### 7.3 Docker Compose Service List

```yaml
services:
  # Infrastructure
  - postgres (port 5432)
  - zookeeper (port 2181)
  - kafka (port 9092)
  - elasticsearch (port 9200)
  - redis (port 6379)

  # Service Registry & Config
  - eureka-server (port 8761)
  - config-server (port 8888)

  # API Gateway
  - api-gateway (port 8080)

  # Core Services
  - auth-service (port 8081)
  - user-service (port 8082)

  # Domain Services
  - profile-service (port 8083)
  - resume-service (port 8084)
  - company-service (port 8085)
  - job-service (port 8086)
  - application-service (port 8087)
  - search-service (port 8088)
  - saved-items-service (port 8089)
  - notification-service (port 8090)
  - analytics-service (port 8091)
  - admin-service (port 8092)
```

---

### 7.4 Startup Order (Critical)

1. **Postgres, Kafka, Zookeeper, Elasticsearch, Redis** (infrastructure)
2. **Eureka Server** (service discovery must be first)
3. **Config Server** (centralized config)
4. **Auth Service, User Service** (core identity services)
5. **All other services** (can start in parallel)
6. **API Gateway** (routes to registered services, so must be last)

**Why this order:**
- Services fail if they can't register with Eureka
- API Gateway crashes if it can't route (needs Eureka)
- Services need DB and Kafka to be healthy

---

## 8. INTERVIEW DEFENSE

### 8.1 Why Microservices Instead of Monolith?

**Argument:** "For a job portal, why not a monolith? It's simpler."

**Defense:**
1. **Team Scalability:** Job portal has distinct domains (jobs, applications, search, notifications). Different teams can own services without merge conflicts.
2. **Technology Flexibility:** Search Service can use Elasticsearch, Notification Service can use Redis queues, without affecting others.
3. **Independent Deployment:** Fix bug in Notification Service without redeploying Job Service. Critical for fast iterations.
4. **Fault Isolation:** If Resume Service crashes (parsing PDF), job search still works.
5. **Scale Independently:** Search Service gets 10x traffic during peak hours; scale only that service, not entire app.

**Trade-offs acknowledged:**
- Distributed transactions (handled via Saga pattern and eventual consistency)
- Network latency (mitigated with caching and async events)
- Operational complexity (justified for a system with 1M+ users)

---

### 8.2 How This Design Scales

**Read-Heavy Scaling (Job Search, Job Details):**
- **Search Service:** Elasticsearch cluster with replicas
- **Job Service:** Redis cache for popular jobs, read replicas in Postgres
- **API Gateway:** Rate limiting per user/IP

**Write-Heavy Scaling (Job Applications During Peak Hiring):**
- **Application Service:** Horizontal scaling (stateless)
- **Kafka:** Partitioned topics for parallel processing
- **Notification Service:** Queue-based processing with workers

**Database Scaling:**
- Each service has its own DB → no single bottleneck
- Postgres read replicas for read-heavy services (Job, Profile)
- Partitioning in Analytics Service by date range

**Geographical Scaling:**
- Multi-region deployment with Elasticsearch clusters per region
- CDN for resume files (S3 + CloudFront)

---

### 8.3 How Data Consistency is Handled

**Problem:** Application submitted, but Search Service hasn't indexed the job yet. User sees "Job not found."

**Solution:**
1. **Eventual Consistency via Kafka:**
   - Job Service publishes `job.published` event
   - Search Service consumes and indexes (usually < 2 seconds lag)
   - Acceptable for search (users tolerate slight staleness)

2. **Synchronous Validation for Critical Writes:**
   - Application Service calls Job Service REST API to check job exists and is ACTIVE
   - Prevents applications to deleted/suspended jobs

3. **Saga Pattern for Distributed Transactions:**
   - Example: Employer deletes company → must delete all jobs → must close all applications
   - Orchestration Service (Admin Service) coordinates:
     - Call Job Service to close jobs
     - Publish events for cleanup
     - If failure, compensating transaction (revert)

4. **Idempotency:**
   - All Kafka consumers use `eventId` to detect duplicates
   - Database unique constraints prevent duplicate applications

---

### 8.4 Common Mistakes and How This Design Avoids Them

#### Mistake 1: Shared Database Across Services
**How avoided:** Each service has its own Postgres DB. Cross-service data fetched via REST APIs or Kafka events.

#### Mistake 2: Synchronous Calls Everywhere
**How avoided:** Kafka for non-critical flows (notifications, analytics). Only validation calls are synchronous.

#### Mistake 3: No API Gateway (Direct Service Access)
**How avoided:** All external requests go through API Gateway. Services are not exposed publicly.

#### Mistake 4: God Service (Job Service Doing Everything)
**How avoided:** Job Service only manages job lifecycle. Applications, search, saved jobs are separate services.

#### Mistake 5: No Centralized Logging/Monitoring
**How avoided:**
- ELK Stack (Elasticsearch, Logstash, Kibana) for logs
- Spring Boot Actuator + Prometheus + Grafana for metrics
- Distributed tracing with Zipkin/Jaeger

#### Mistake 6: Hard-Coded Service URLs
**How avoided:** Eureka for service discovery. Services call `http://job-service/api/jobs/{id}`, Gateway resolves via Eureka.

#### Mistake 7: No Data Validation at Gateway
**How avoided:** API Gateway performs JWT validation, rate limiting, request validation before routing.

#### Mistake 8: Tight Coupling via Kafka
**How avoided:** Services publish domain events (not commands). Consumers decide what to do. New consumer can be added without changing producer.

#### Mistake 9: No Database Migration Strategy
**How avoided:** Flyway in each service. Schema versions tracked independently.

#### Mistake 10: No Graceful Degradation
**How avoided:**
- If Search Service is down, show cached popular jobs
- If Notification Service is down, queue in Kafka (retries when service is back)
- Circuit breaker pattern with Resilience4j

---

### 8.5 Technical Depth Questions (Likely Interview Scenarios)

**Q1: How do you prevent duplicate job applications?**
**A:** Unique constraint on `(job_id, applicant_user_id)` in Application Service DB. If user retries, DB rejects with unique violation. Controller catches exception and returns 409 Conflict with message "Already applied."

---

**Q2: How does Elasticsearch stay in sync with Job Service?**
**A:**
1. Job Service publishes `job.created`, `job.updated`, `job.deleted` events to Kafka
2. Search Service consumes events and updates Elasticsearch index
3. If Search Service was down, Kafka retains events (retention: 7 days)
4. On restart, Search Service resumes from last committed offset
5. For full resync (disaster recovery), Admin triggers `/api/search/reindex` which fetches all jobs from Job Service

---

**Q3: How do you handle job expiry (jobs older than 30 days should auto-close)?**
**A:**
- Spring Scheduler in Job Service runs daily at 2 AM
- Queries jobs with `status=ACTIVE AND expires_at < NOW()`
- Updates status to EXPIRED
- Publishes `job.expired` event
- Search Service removes from index

---

**Q4: What if an employer tries to update a job they don't own?**
**A:**
- JWT contains `userId`
- Job Service fetches job from DB, checks `job.posted_by_user_id == userId`
- If mismatch, throws `UnauthorizedAccessException` (403 Forbidden)

---

**Q5: How do you implement "Jobs you may be interested in" recommendations?**
**A:**
1. Analytics Service tracks:
   - Jobs user viewed
   - Jobs user applied to
   - User's profile skills
2. Analytics Service runs nightly job to generate recommendations (collaborative filtering or content-based)
3. Stores recommendations in Redis (key: `user:{userId}:recommended_jobs`, value: `[jobId1, jobId2, ...]`)
4. Job Service reads from Redis when user requests recommendations
5. If Redis miss, fallback: fetch jobs matching user's skills from Search Service

---

**Q6: How do you ensure GDPR compliance (user requests data deletion)?**
**A:**
1. User calls Admin Service: `DELETE /api/admin/users/{userId}/gdpr`
2. Admin Service orchestrates (Saga pattern):
   - User Service: anonymize user data (`email → deleted_user_123@deleted.com`)
   - Profile Service: delete profile
   - Resume Service: delete files from S3
   - Application Service: anonymize applications (keep for employer records)
   - Search Service: remove from Elasticsearch
   - Analytics Service: anonymize events
3. Each service publishes `user.data_deleted` event when done
4. Admin Service tracks completion, sends confirmation email

---

**Q7: How do you handle high traffic during "job posting" times (e.g., all companies post jobs Monday 9 AM)?**
**A:**
- Job Service: Horizontally scale pods (Kubernetes HPA based on CPU/memory)
- Kafka: Partitioned topics for `job.published` (10 partitions → 10 parallel consumers in Search Service)
- Search Service: Batch indexing (accumulate 100 events, bulk index to Elasticsearch)
- Postgres: Connection pooling (HikariCP), read replicas for GET requests

---

**Q8: What if Notification Service is slow and Kafka consumer lag builds up?**
**A:**
- Monitor consumer lag (Kafka Manager / Burrow)
- If lag > 10,000 messages:
  - Scale Notification Service horizontally (more consumer instances)
  - Increase Kafka partitions for `notification.send` topic
  - Implement priority queue (critical notifications in separate topic)
- Temporary mitigation: Disable low-priority notifications (marketing emails)

---

**Q9: How do you test this microservices system?**
**A:**
1. **Unit Tests:** JUnit + Mockito for service layer (mock repositories)
2. **Integration Tests:** Testcontainers (spin up Postgres, Kafka in Docker for tests)
3. **Contract Tests:** Spring Cloud Contract (ensure API contracts between services don't break)
4. **End-to-End Tests:** Postman/Newman scripts, run against docker-compose stack
5. **Performance Tests:** JMeter/Gatling for load testing (simulate 10,000 concurrent job applications)

---

**Q10: How do you deploy this to production (AWS)?**
**A:**
1. **Compute:** EKS (Kubernetes) with separate namespaces per environment (dev, staging, prod)
2. **Database:** RDS Postgres with Multi-AZ, automated backups
3. **Kafka:** Amazon MSK (managed Kafka)
4. **Elasticsearch:** Amazon OpenSearch Service
5. **File Storage:** S3 for resumes
6. **Secrets:** AWS Secrets Manager (DB passwords, JWT secret)
7. **CI/CD:** GitHub Actions → Build Docker images → Push to ECR → Deploy to EKS via Helm charts
8. **Monitoring:** CloudWatch Logs, Prometheus + Grafana, Jaeger for tracing

---

## FINAL NOTES

This architecture is designed for **10M+ users, 1M+ active jobs, 100K+ daily applications**.

**Scalability proof:**
- Naukri handles 75M users with similar architecture
- LinkedIn Jobs handles 800M users with microservices + Kafka

**Cost-efficiency:**
- Each service can use smallest instance (1GB RAM) initially
- Scale only bottlenecks (Search, Application services during peak)

**Maintainability:**
- Clear service boundaries → new developer knows where to add "video interview" feature (new service)
- Kafka events → easy to add new consumers without changing producers

**Interview readiness:**
- Can defend every design choice
- Can draw sequence diagrams on whiteboard
- Can explain trade-offs (e.g., eventual consistency vs. strong consistency)

This is NOT a toy project. This is production-grade architecture used by real job portals.
