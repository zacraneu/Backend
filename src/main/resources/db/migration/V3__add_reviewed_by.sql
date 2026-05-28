ALTER TABLE applications
    ADD COLUMN IF NOT EXISTS reviewed_by UUID;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conname = 'fk_applications_reviewed_by_users'
    ) THEN
        ALTER TABLE applications
            ADD CONSTRAINT fk_applications_reviewed_by_users
            FOREIGN KEY (reviewed_by) REFERENCES users(id) ON DELETE SET NULL;
    END IF;
END $$;

CREATE INDEX IF NOT EXISTS idx_applications_reviewed_by
    ON applications(reviewed_by);
