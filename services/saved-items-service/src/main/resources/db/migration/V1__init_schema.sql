-- Saved Jobs Table
CREATE TABLE saved_jobs (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    job_id UUID NOT NULL,
    saved_at TIMESTAMP NOT NULL,
    UNIQUE(user_id, job_id)
);

CREATE INDEX idx_saved_jobs_user_id ON saved_jobs(user_id);

-- Saved Candidates Table
CREATE TABLE saved_candidates (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    candidate_user_id UUID NOT NULL,
    notes TEXT,
    saved_at TIMESTAMP NOT NULL,
    UNIQUE(user_id, candidate_user_id)
);

CREATE INDEX idx_saved_candidates_user_id ON saved_candidates(user_id);

-- Saved Searches Table
CREATE TABLE saved_searches (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    search_name VARCHAR(255) NOT NULL,
    search_query JSONB NOT NULL,
    email_alerts_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL
);

CREATE INDEX idx_saved_searches_user_id ON saved_searches(user_id);
