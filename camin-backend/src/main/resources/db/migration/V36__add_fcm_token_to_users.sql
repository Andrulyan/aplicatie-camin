-- Add FCM token field to users table for push notifications
ALTER TABLE users ADD COLUMN fcm_token VARCHAR(500) DEFAULT NULL COMMENT 'Firebase Cloud Messaging token for push notifications';

-- Create index for efficient FCM token lookups
CREATE INDEX idx_users_fcm_token ON users(fcm_token);
