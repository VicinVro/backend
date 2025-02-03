-- Create ENUM type first
CREATE TYPE gender_type AS ENUM ('Male', 'Female', 'Others');

-- Create user_auth table
CREATE TABLE IF NOT EXISTS user_auth (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255),
    create_profile_auth_provider VARCHAR(255) NOT NULL,
    google_auth_login BOOLEAN,
    google_access_token_oauth TEXT,
    last_auth_provider VARCHAR(50),
    email_confirmed_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create user_profile table
CREATE TABLE IF NOT EXISTS user_profile (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    full_name VARCHAR(255),
    profile_url VARCHAR(255),
    gender gender_type,
    phone_number VARCHAR(255),
    is_email_verified BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE
);
