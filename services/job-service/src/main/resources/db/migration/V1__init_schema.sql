-- Jobs Table
CREATE TABLE jobs (
    id UUID PRIMARY KEY,
    company_id UUID NOT NULL,
    posted_by_user_id UUID NOT NULL,
    title VARCHAR(500) NOT NULL,
    description TEXT NOT NULL,
    requirements TEXT,
    responsibilities TEXT,
    salary_min DECIMAL(15,2),
    salary_max DECIMAL(15,2),
    salary_currency VARCHAR(10) NOT NULL DEFAULT 'INR',
    location VARCHAR(500),
    remote_policy VARCHAR(50) CHECK (remote_policy IN ('OFFICE', 'REMOTE', 'HYBRID')),
    employment_type VARCHAR(50) NOT NULL CHECK (employment_type IN ('FULL_TIME', 'PART_TIME', 'CONTRACT', 'INTERNSHIP')),
    experience_min_years INTEGER,
    experience_max_years INTEGER,
    status VARCHAR(50) NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'ACTIVE', 'PAUSED', 'CLOSED', 'EXPIRED', 'SUSPENDED')),
    applicant_count INTEGER NOT NULL DEFAULT 0,
    views_count INTEGER NOT NULL DEFAULT 0,
    posted_at TIMESTAMP,
    expires_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE INDEX idx_jobs_company_id ON jobs(company_id);
CREATE INDEX idx_jobs_posted_by_user_id ON jobs(posted_by_user_id);
CREATE INDEX idx_jobs_status ON jobs(status);
CREATE INDEX idx_jobs_location ON jobs(location);
CREATE INDEX idx_jobs_posted_at ON jobs(posted_at);
CREATE INDEX idx_jobs_status_expires_at ON jobs(status, expires_at);

-- Job Skills Table
CREATE TABLE job_skills (
    id UUID PRIMARY KEY,
    job_id UUID NOT NULL,
    skill_name VARCHAR(255) NOT NULL,
    is_mandatory BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE INDEX idx_job_skills_job_id ON job_skills(job_id);
CREATE INDEX idx_job_skills_skill_name ON job_skills(skill_name);
