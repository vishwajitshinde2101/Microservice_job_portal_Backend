-- Search Query Logs Table
CREATE TABLE search_query_logs (
    id UUID PRIMARY KEY,
    user_id UUID,
    query_text VARCHAR(1000) NOT NULL,
    filters JSONB,
    results_count INTEGER,
    searched_at TIMESTAMP NOT NULL
);

CREATE INDEX idx_search_logs_user_id ON search_query_logs(user_id);
CREATE INDEX idx_search_logs_searched_at ON search_query_logs(searched_at);
