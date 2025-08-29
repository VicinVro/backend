-- Add location privacy and performance enhancements

-- Add proximity radius and privacy settings to user_profile
ALTER TABLE app.user_profile ADD COLUMN IF NOT EXISTS proximity_radius_meters DOUBLE PRECISION DEFAULT 5000.0;
ALTER TABLE app.user_profile ADD COLUMN IF NOT EXISTS location_sharing_enabled BOOLEAN NOT NULL DEFAULT true;
ALTER TABLE app.user_profile ADD COLUMN IF NOT EXISTS location_sharing_mode VARCHAR(20) DEFAULT 'PUBLIC';

-- Create spatial index for better query performance on user_location
CREATE INDEX IF NOT EXISTS idx_user_location_geography 
ON app.user_location USING GIST (location);

-- Add comment to explain the spatial index
COMMENT ON INDEX app.idx_user_location_geography IS 'Spatial index for efficient proximity queries using PostGIS';

-- Create index on user_id for faster lookups
CREATE INDEX IF NOT EXISTS idx_user_location_user_id 
ON app.user_location (user_id);

-- Create index on last_updated for rate limiting queries
CREATE INDEX IF NOT EXISTS idx_user_location_last_updated 
ON app.user_location (last_updated);

-- Add constraints for location sharing mode
ALTER TABLE app.user_profile 
ADD CONSTRAINT chk_location_sharing_mode 
CHECK (location_sharing_mode IN ('PUBLIC', 'FRIENDS_ONLY', 'OFF'));

-- Add constraint for proximity radius (between 100m and 50km)
ALTER TABLE app.user_profile 
ADD CONSTRAINT chk_proximity_radius_meters 
CHECK (proximity_radius_meters >= 100 AND proximity_radius_meters <= 50000);