-- Default admin: admin@trainbooking.com / Admin@123
-- BCrypt hash generated with strength 10
INSERT INTO users (full_name, email, password, phone, role, enabled, created_at, updated_at, version)
VALUES (
           'System Admin',
           'admin@trainbooking.com',
           '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
           '9999999999',
           'ADMIN',
           TRUE,
           NOW(),
           NOW(),
           0
       );