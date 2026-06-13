-- This file is NOT executed automatically. Review existing indexes, then apply once
-- to the MariaDB database before load testing. Extra/duplicate indexes consume disk
-- and make INSERT/UPDATE/DELETE slower.

-- Supports: WHERE deleted_at IS NULL ORDER BY movie_id DESC with pagination.
CREATE INDEX idx_movies_active_page
    ON movies (deleted_at, movie_id);

-- Supports: WHERE deleted_at IS NULL AND status = ? ORDER BY movie_id DESC.
CREATE INDEX idx_movies_active_status_page
    ON movies (deleted_at, status, movie_id);

-- Supports finding the newest unused OTP for one user and code.
CREATE INDEX idx_password_reset_lookup
    ON password_reset_tokens (user_id, otp_code, used, created_at);
