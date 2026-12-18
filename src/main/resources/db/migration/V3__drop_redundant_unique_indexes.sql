-- Drop indexes that duplicate UNIQUE constraints
-- PostgreSQL automatically creates an index for every UNIQUE column
DROP INDEX IF EXISTS idx_users_email;
DROP INDEX IF EXISTS idx_urls_short_code;
DROP INDEX IF EXISTS idx_api_keys_key_hash;
DROP INDEX IF EXISTS idx_refresh_tokens_token;
