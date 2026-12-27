-- DEV ONLY. This folder is loaded only by the "dev" Spring profile (application-dev.yml).
-- The next migration in db/migration must be V4 or higher, because V3 is taken here.
-- Every demo account uses the password: demo1234
INSERT INTO users (email, password_hash, full_name, role, store_id) VALUES
    ('customer@quickdrop.test', '$2y$10$HTsyFg1dgk.7V7DIMamHQeSmxkI/1vdASKvvp8Pxba5OaCVHrN2pe', 'Demo Customer', 'CUSTOMER', NULL),
    ('rider@quickdrop.test', '$2y$10$HTsyFg1dgk.7V7DIMamHQeSmxkI/1vdASKvvp8Pxba5OaCVHrN2pe', 'Demo Rider', 'RIDER', NULL),
    ('admin@quickdrop.test', '$2y$10$HTsyFg1dgk.7V7DIMamHQeSmxkI/1vdASKvvp8Pxba5OaCVHrN2pe', 'Demo Admin', 'ADMIN', NULL),
    ('staff@quickdrop.test', '$2y$10$HTsyFg1dgk.7V7DIMamHQeSmxkI/1vdASKvvp8Pxba5OaCVHrN2pe', 'Demo Staff (Sector 14)', 'STORE_STAFF',
        (SELECT id FROM store WHERE name = 'QuickDrop Sector 14')),
    ('staff2@quickdrop.test', '$2y$10$HTsyFg1dgk.7V7DIMamHQeSmxkI/1vdASKvvp8Pxba5OaCVHrN2pe', 'Demo Staff (Cyber City)', 'STORE_STAFF',
        (SELECT id FROM store WHERE name = 'QuickDrop Cyber City'));
