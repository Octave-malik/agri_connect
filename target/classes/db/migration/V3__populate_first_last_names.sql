-- V3_populate_first_last_name.sql
-- Populate first_name and last_name for existing users

UPDATE users
SET 
    first_name = CASE username
        WHEN 'mbueno' THEN 'Michael'
        WHEN 'ndenoh' THEN 'Nicholas'
        WHEN 'kavuti' THEN 'Kevin'
        WHEN 'SysAdmin' THEN 'System'
        WHEN 'mwaniki' THEN 'Martin'
        ELSE 'Unknown'
    END,
    last_name = username
WHERE first_name IS NULL OR last_name IS NULL;
