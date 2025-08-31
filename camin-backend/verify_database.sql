-- Database Verification Script for Import Issues
-- This script checks for potential problems that could cause import failures

USE camin_db;

-- 1. Check for duplicate emails in users table
SELECT 'DUPLICATE_EMAILS' as issue_type, email, COUNT(*) as count
FROM users 
GROUP BY email 
HAVING COUNT(*) > 1;

-- 2. Check for missing required fields in users table
SELECT 'MISSING_EMAIL' as issue_type, id, username, fullName
FROM users 
WHERE email IS NULL OR email = '';

SELECT 'MISSING_ROLE' as issue_type, id, email, username
FROM users 
WHERE role IS NULL OR role = '';

SELECT 'MISSING_FUNDING_TYPE' as issue_type, id, email, username
FROM users 
WHERE fundingType IS NULL OR fundingType = '';

-- 3. Check for invalid enum values in users table
SELECT 'INVALID_GENDER' as issue_type, id, email, gender
FROM users 
WHERE gender NOT IN ('M', 'F') AND gender IS NOT NULL;

SELECT 'INVALID_FUNDING_TYPE' as issue_type, id, email, fundingType
FROM users 
WHERE fundingType NOT IN ('BUDGET', 'TAXA') AND fundingType IS NOT NULL;

SELECT 'INVALID_ROLE' as issue_type, id, email, role
FROM users 
WHERE role NOT IN ('STUDENT', 'ADMIN') AND role IS NOT NULL;

-- 4. Check housing_requests for incomplete data
SELECT 'MISSING_EMAIL_IN_REQUESTS' as issue_type, id, student_id
FROM housing_requests 
WHERE student_id IS NULL;

SELECT 'INVALID_STATUS' as issue_type, id, student_id, status
FROM housing_requests 
WHERE status NOT IN ('SUBMITTED', 'APPROVED', 'REJECTED', 'CANCELLED') AND status IS NOT NULL;

-- 5. Check preference_profiles for invalid links
SELECT 'ORPHANED_PREFERENCES' as issue_type, id, user_id
FROM preference_profiles 
WHERE user_id NOT IN (SELECT id FROM users);

-- 6. Check for orphaned housing_requests
SELECT 'ORPHANED_REQUESTS' as issue_type, id, student_id
FROM housing_requests 
WHERE student_id NOT IN (SELECT id FROM users);

-- 7. Check table structures and constraints
SHOW CREATE TABLE users;
SHOW CREATE TABLE housing_requests;
SHOW CREATE TABLE preference_profiles;

-- 8. Check indexes
SHOW INDEX FROM users;
SHOW INDEX FROM housing_requests;
SHOW INDEX FROM preference_profiles;

-- 9. Count records in each table
SELECT 'TABLE_COUNTS' as info, 'users' as table_name, COUNT(*) as count FROM users
UNION ALL
SELECT 'TABLE_COUNTS' as info, 'housing_requests' as table_name, COUNT(*) as count FROM housing_requests
UNION ALL
SELECT 'TABLE_COUNTS' as info, 'preference_profiles' as table_name, COUNT(*) as count FROM preference_profiles;

-- 10. Check for any NULL values in critical fields
SELECT 'NULL_VALUES_CHECK' as issue_type, 'users.email' as field, COUNT(*) as null_count
FROM users WHERE email IS NULL
UNION ALL
SELECT 'NULL_VALUES_CHECK' as issue_type, 'users.role' as field, COUNT(*) as null_count
FROM users WHERE role IS NULL
UNION ALL
SELECT 'NULL_VALUES_CHECK' as issue_type, 'housing_requests.student_id' as field, COUNT(*) as null_count
FROM housing_requests WHERE student_id IS NULL;
