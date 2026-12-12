CREATE TABLE apod_favorites (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    apod_date DATE NOT NULL REFERENCES apod_entries(date) ON DELETE CASCADE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uk_apod_favorites_user_date
        UNIQUE (user_id, apod_date)
);

CREATE INDEX idx_apod_favorites_user_id
    ON apod_favorites(user_id);