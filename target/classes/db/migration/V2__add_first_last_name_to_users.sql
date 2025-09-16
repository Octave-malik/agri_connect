-- V2__add_first_last_name_to_users.sql (UPDATED)
-- Migration: Add first_name and last_name to users table (if they don't exist)
-- Version: V2

-- Check and add first_name column if it doesn't exist
SET @col_exists = 0;
SELECT COUNT(*) INTO @col_exists 
FROM information_schema.COLUMNS 
WHERE TABLE_SCHEMA = 'agri_db' 
  AND TABLE_NAME = 'users' 
  AND COLUMN_NAME = 'first_name';

SET @sql = IF(@col_exists = 0, 
    'ALTER TABLE users ADD COLUMN first_name VARCHAR(100) AFTER username', 
    'SELECT "first_name column already exists" AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Check and add last_name column if it doesn't exist
SET @col_exists = 0;
SELECT COUNT(*) INTO @col_exists 
FROM information_schema.COLUMNS 
WHERE TABLE_SCHEMA = 'agri_db' 
  AND TABLE_NAME = 'users' 
  AND COLUMN_NAME = 'last_name';

SET @sql = IF(@col_exists = 0, 
    'ALTER TABLE users ADD COLUMN last_name VARCHAR(100) AFTER first_name', 
    'SELECT "last_name column already exists" AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;