UPDATE users
SET role = 'USER'
WHERE role IS NULL;

ALTER TABLE users
    ALTER COLUMN role SET DEFAULT 'USER';

ALTER TABLE users
    ADD CONSTRAINT chk_users_role
    CHECK (role IN ('USER', 'ADMIN'));

CREATE INDEX IF NOT EXISTS idx_users_role ON users(role);
