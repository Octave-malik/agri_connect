-- V4__make_first_last_name_not_null.sql (ENHANCED)
-- Enforce that first_name and last_name must always be provided

-- Update any NULL values before applying NOT NULL constraint
UPDATE users 
SET first_name = 'Unknown' 
WHERE first_name IS NULL OR first_name = '';

UPDATE users 
SET last_name = 'Unknown' 
WHERE last_name IS NULL OR last_name = '';

-- Apply NOT NULL constraint only if not already present
SET @constraint_exists = 0;
SELECT COUNT(*) INTO @constraint_exists
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = 'agri_db'
  AND TABLE_NAME = 'users'
  AND COLUMN_NAME = 'first_name'
  AND IS_NULLABLE = 'NO';

SET @sql = IF(@constraint_exists = 0,
    'ALTER TABLE users MODIFY COLUMN first_name VARCHAR(255) NOT NULL',
    'SELECT "first_name is already NOT NULL" AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Same for last_name
SET @constraint_exists = 0;
SELECT COUNT(*) INTO @constraint_exists
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = 'agri_db'
  AND TABLE_NAME = 'users'
  AND COLUMN_NAME = 'last_name'
  AND IS_NULLABLE = 'NO';

SET @sql = IF(@constraint_exists = 0,
    'ALTER TABLE users MODIFY COLUMN last_name VARCHAR(255) NOT NULL',
    'SELECT "last_name is already NOT NULL" AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;