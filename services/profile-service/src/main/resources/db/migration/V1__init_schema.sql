-- Job Seeker Profiles Table
CREATE TABLE job_seeker_profiles (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL UNIQUE,
    full_name VARCHAR(255) NOT NULL,
    headline VARCHAR(500),
    summary TEXT,
    current_location VARCHAR(255),
    preferred_locations JSONB,
    current_salary BIGINT,
    expected_salary BIGINT,
    notice_period_days INTEGER,
    profile_visibility VARCHAR(50) NOT NULL DEFAULT 'PUBLIC' CHECK (profile_visibility IN ('PUBLIC', 'PRIVATE', 'EMPLOYER_ONLY')),
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE INDEX idx_job_seeker_profiles_user_id ON job_seeker_profiles(user_id);
CREATE INDEX idx_job_seeker_profiles_visibility ON job_seeker_profiles(profile_visibility);
CREATE INDEX idx_job_seeker_profiles_preferred_locations ON job_seeker_profiles USING GIN(preferred_locations);

-- Experiences Table
CREATE TABLE experiences (
    id UUID PRIMARY KEY,
    profile_id UUID NOT NULL,
    company_name VARCHAR(255) NOT NULL,
    title VARCHAR(255) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE,
    currently_working BOOLEAN NOT NULL DEFAULT FALSE,
    description TEXT,
    created_at TIMESTAMP NOT NULL,
    FOREIGN KEY (profile_id) REFERENCES job_seeker_profiles(id) ON DELETE CASCADE
);

CREATE INDEX idx_experiences_profile_id ON experiences(profile_id);

-- Educations Table
CREATE TABLE educations (
    id UUID PRIMARY KEY,
    profile_id UUID NOT NULL,
    institution VARCHAR(255) NOT NULL,
    degree VARCHAR(255) NOT NULL,
    field_of_study VARCHAR(255),
    start_year INTEGER NOT NULL,
    end_year INTEGER,
    grade VARCHAR(50),
    created_at TIMESTAMP NOT NULL,
    FOREIGN KEY (profile_id) REFERENCES job_seeker_profiles(id) ON DELETE CASCADE
);

CREATE INDEX idx_educations_profile_id ON educations(profile_id);

-- Skills Table
CREATE TABLE skills (
    id UUID PRIMARY KEY,
    profile_id UUID NOT NULL,
    skill_name VARCHAR(255) NOT NULL,
    proficiency_level VARCHAR(50) CHECK (proficiency_level IN ('BEGINNER', 'INTERMEDIATE', 'EXPERT')),
    created_at TIMESTAMP NOT NULL,
    FOREIGN KEY (profile_id) REFERENCES job_seeker_profiles(id) ON DELETE CASCADE
);

CREATE INDEX idx_skills_profile_id ON skills(profile_id);
CREATE INDEX idx_skills_skill_name ON skills(skill_name);

-- Certifications Table
CREATE TABLE certifications (
    id UUID PRIMARY KEY,
    profile_id UUID NOT NULL,
    name VARCHAR(255) NOT NULL,
    issuing_organization VARCHAR(255) NOT NULL,
    issue_date DATE NOT NULL,
    expiry_date DATE,
    credential_url VARCHAR(500),
    created_at TIMESTAMP NOT NULL,
    FOREIGN KEY (profile_id) REFERENCES job_seeker_profiles(id) ON DELETE CASCADE
);

CREATE INDEX idx_certifications_profile_id ON certifications(profile_id);
