-- Job View Events Table
CREATE TABLE job_view_events (
    id UUID PRIMARY KEY,
    job_id UUID NOT NULL,
    user_id UUID,
    viewed_at TIMESTAMP NOT NULL,
    source VARCHAR(50) CHECK (source IN ('SEARCH', 'DIRECT_LINK', 'RECOMMENDATION'))
);

CREATE INDEX idx_job_views_job_id ON job_view_events(job_id);
CREATE INDEX idx_job_views_viewed_at ON job_view_events(viewed_at);

-- Profile View Events Table
CREATE TABLE profile_view_events (
    id UUID PRIMARY KEY,
    profile_user_id UUID NOT NULL,
    viewed_by_user_id UUID NOT NULL,
    viewed_at TIMESTAMP NOT NULL
);

CREATE INDEX idx_profile_views_profile_user_id ON profile_view_events(profile_user_id);
CREATE INDEX idx_profile_views_viewed_at ON profile_view_events(viewed_at);

-- Aggregated Stats Table
CREATE TABLE aggregated_stats (
    id UUID PRIMARY KEY,
    metric_name VARCHAR(255) NOT NULL,
    dimension VARCHAR(255) NOT NULL,
    dimension_value VARCHAR(500) NOT NULL,
    metric_value DECIMAL(20,2) NOT NULL,
    period VARCHAR(50) NOT NULL CHECK (period IN ('DAILY', 'WEEKLY', 'MONTHLY')),
    date DATE NOT NULL
);

CREATE INDEX idx_agg_stats_metric ON aggregated_stats(metric_name, dimension);
CREATE INDEX idx_agg_stats_date ON aggregated_stats(date);
