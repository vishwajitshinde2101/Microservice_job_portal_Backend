-- Companies Table
CREATE TABLE companies (
    id UUID PRIMARY KEY,
    name VARCHAR(500) NOT NULL,
    slug VARCHAR(500) UNIQUE,
    description TEXT,
    logo_url VARCHAR(1000),
    website VARCHAR(500),
    industry VARCHAR(255),
    company_size VARCHAR(50) NOT NULL CHECK (company_size IN ('ONE_TO_TEN', 'ELEVEN_TO_FIFTY', 'FIFTY_ONE_TO_TWO_HUNDRED', 'TWO_HUNDRED_ONE_TO_FIVE_HUNDRED', 'FIVE_HUNDRED_PLUS')),
    headquarters_location VARCHAR(500),
    founded_year INTEGER,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING_VERIFICATION' CHECK (status IN ('PENDING_VERIFICATION', 'VERIFIED', 'SUSPENDED')),
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE INDEX idx_companies_slug ON companies(slug);
CREATE INDEX idx_companies_status ON companies(status);
CREATE INDEX idx_companies_industry ON companies(industry);

-- Company Admins Table
CREATE TABLE company_admins (
    id UUID PRIMARY KEY,
    company_id UUID NOT NULL,
    user_id UUID NOT NULL,
    role VARCHAR(50) NOT NULL CHECK (role IN ('OWNER', 'ADMIN', 'RECRUITER')),
    added_at TIMESTAMP NOT NULL,
    UNIQUE(company_id, user_id)
);

CREATE INDEX idx_company_admins_company_id ON company_admins(company_id);
CREATE INDEX idx_company_admins_user_id ON company_admins(user_id);
