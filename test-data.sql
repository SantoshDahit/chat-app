-- Test users for the chat application
-- Password for all users: password123

-- Clear existing data (optional, use with caution)
-- DELETE FROM message_reactions;
-- DELETE FROM message_status;
-- DELETE FROM message_attachments;
-- DELETE FROM messages;
-- DELETE FROM conversation_participants;
-- DELETE FROM conversations;
-- DELETE FROM users;

-- Insert test users
INSERT INTO users (username, email, display_name, password, status, created_at, updated_at) VALUES
('john', 'john@example.com', 'John Doe', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'OFFLINE', NOW(), NOW()),
('jane', 'jane@example.com', 'Jane Smith', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'OFFLINE', NOW(), NOW()),
('bob', 'bob@example.com', 'Bob Wilson', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'OFFLINE', NOW(), NOW()),
('alice', 'alice@example.com', 'Alice Johnson', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'OFFLINE', NOW(), NOW()),
('charlie', 'charlie@example.com', 'Charlie Brown', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'OFFLINE', NOW(), NOW());

-- Note: Password is 'password123' hashed with BCrypt
-- To generate your own BCrypt password, you can use online tools or:
-- In Spring Boot, use: new BCryptPasswordEncoder().encode("yourpassword")
