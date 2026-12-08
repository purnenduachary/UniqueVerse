CREATE TABLE apod_entries (
    date DATE PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    explanation TEXT,
    media_type VARCHAR(20) NOT NULL,
    url TEXT NOT NULL,
    hdurl TEXT,
    copyright VARCHAR(255)
);
