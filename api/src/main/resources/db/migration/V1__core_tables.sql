-- Create ENUM type for gender
CREATE TYPE gender_type AS ENUM ('Male', 'Female', 'Others');

-- Create ENUM type for preferred language
CREATE TYPE preferred_language_type AS ENUM ('ENGLISH', 'SPANISH', 'FRENCH', 'GERMAN', 'CHINESE');

-- Create ENUM type for nationality
CREATE TYPE nationality_type AS ENUM ('Indian', 'American', 'British', 'French', 'German', 'Japanese');

-- Create ENUM types for user-specific fields
CREATE TYPE profession_type AS ENUM ('SoftwareDeveloper', 'Designer', 'BusinessAnalyst', 'QAEngineer');
CREATE TYPE skills_type AS ENUM ('Java', 'Python', 'JavaScript', 'React', 'NodeJS');
CREATE TYPE hobbies_type AS ENUM ('Reading', 'Gaming', 'Traveling', 'Painting');
CREATE TYPE interests_type AS ENUM ('Technology', 'Finance', 'Healthcare', 'Science');
CREATE TYPE availability_type AS ENUM ('FullTime', 'PartTime', 'Freelance');
CREATE TYPE gen_type AS ENUM ('GenX', 'Millennial', 'GenZ');
CREATE TYPE education_type AS ENUM ('HighSchool', 'Bachelors', 'Masters', 'PhD');
-- Create ENUM type for authentication providers

CREATE TYPE auth_provider_type AS ENUM ('Manual','Google','Facebook');

-- ==============================
-- TABLE: user_auth (User Authentication)
-- ==============================
CREATE TABLE IF NOT EXISTS user_auth (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255),
    reset_password_otp VARCHAR(10),
    phone_otp VARCHAR(10),
    is_phone_no_verified BOOLEAN NOT NULL DEFAULT FALSE,
    phone_otp_expiry TIMESTAMP WITH TIME ZONE,
    reset_password_otp_expiry TIMESTAMP WITH TIME ZONE,
    email_confirmed_at TIMESTAMP WITH TIME ZONE,
    deleted_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    google_auth_login BOOLEAN,
    google_access_token_oauth TEXT,
    google_user_id VARCHAR(255),
    create_profile_auth_provider auth_provider_type NOT NULL,
    last_auth_provider auth_provider_type
);

-- ==============================
-- TABLE: user_auth_providers (Stores multiple authentication providers per user)
-- ==============================
CREATE TABLE IF NOT EXISTS user_auth_providers (
    user_id UUID NOT NULL,
    provider auth_provider_type NOT NULL,
    PRIMARY KEY (user_id, provider),
    FOREIGN KEY (user_id) REFERENCES user_auth(id) ON DELETE CASCADE
);

-- ==============================
-- TABLE: user_profile (User Profile Information)
-- ==============================
CREATE TABLE IF NOT EXISTS user_profile (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    full_name VARCHAR(255),
    profile_url VARCHAR(255),
    gender gender_type,
    username VARCHAR(50) NOT NULL UNIQUE,
    phone_number VARCHAR(20),
    is_email_verified BOOLEAN NOT NULL DEFAULT FALSE CHECK (is_email_verified IN (TRUE, FALSE)),
    date_of_birth DATE CHECK (date_of_birth <= CURRENT_DATE), -- Ensures valid DOB
    user_profession profession_type,
    user_skills skills_type[], -- Stores multiple skills as an array
    user_hobbies hobbies_type[], -- Stores multiple hobbies as an array
    user_interests interests_type[], -- Stores multiple interests as an array
    user_availability availability_type,
    user_gen gen_type,
    user_education JSONB, -- Stores educational qualifications as JSON key-value pairs
    preferred_lang preferred_language_type,
    is_user_adult BOOLEAN NOT NULL DEFAULT FALSE CHECK (is_user_adult IN (TRUE, FALSE)),
    nationality nationality_type,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL
);

---- Enable PostGIS Extension (Run only if not already enabled)
--CREATE EXTENSION IF NOT EXISTS postgis;
--
---- Create Table for User Locations
--CREATE TABLE user_location (
--    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
--    user_id UUID NOT NULL UNIQUE,
--    location GEOGRAPHY(Point, 4326) NOT NULL,
--    last_updated TIMESTAMP DEFAULT CURRENT_TIMESTAMP
--);
--
---- Create Index for Faster Geospatial Queries
--CREATE INDEX idx_user_location ON user_location USING GIST(location);
