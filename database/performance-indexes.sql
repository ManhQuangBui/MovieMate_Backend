-- File này KHÔNG tự động chạy. Cần kiểm tra index hiện có rồi mới chạy một lần
-- trên MariaDB trước khi test hiệu năng. Index thừa hoặc trùng sẽ tốn ổ đĩa và
-- làm INSERT/UPDATE/DELETE chậm hơn.

-- Hỗ trợ query phân trang: WHERE deleted_at IS NULL ORDER BY movie_id DESC.
CREATE INDEX idx_movies_active_page
    ON movies (deleted_at, movie_id);

-- Hỗ trợ lọc trạng thái: WHERE deleted_at IS NULL AND status = ? ORDER BY movie_id DESC.
CREATE INDEX idx_movies_active_status_page
    ON movies (deleted_at, status, movie_id);

-- Hỗ trợ tìm OTP mới nhất và chưa sử dụng của một user.
CREATE INDEX idx_password_reset_lookup
    ON password_reset_tokens (user_id, otp_code, used, created_at);
