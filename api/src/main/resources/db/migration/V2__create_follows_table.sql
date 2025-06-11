-- This allows us to generate UUIDs automatically
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- This creates the "follows" table inside your "app" schema
CREATE TABLE IF NOT EXISTS app.follows (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    follower_id UUID NOT NULL,
    following_id UUID NOT NULL,
    followed_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT unique_follows UNIQUE (follower_id, following_id)
);
