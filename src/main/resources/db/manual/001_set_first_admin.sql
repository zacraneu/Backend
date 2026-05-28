-- Run manually after the first user with admin email is registered.
-- TZ reference:
-- UPDATE users SET role = 'ADMIN' WHERE email = 'admin@example.com';

UPDATE users
SET role = 'ADMIN',
    updated_at = NOW()
WHERE email = 'admin@example.com';
