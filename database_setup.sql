-- LEARNKNOW PostgreSQL database setup
-- Run these statements while connected to the PostgreSQL maintenance database (usually postgres).
-- CREATE DATABASE cannot run inside a normal transaction. Execute each statement separately
-- in pgAdmin Query Tool with autocommit enabled, or run this file with psql in autocommit mode.
-- Existing databases are not modified or deleted.

CREATE DATABASE learnknow_auth;
CREATE DATABASE learnknow_course;
CREATE DATABASE learnknow_access;
CREATE DATABASE learnknow_assignment;
CREATE DATABASE learnknow_usage;
CREATE DATABASE learnknow_ai;

-- If a database already exists, skip that statement and continue with the others.
