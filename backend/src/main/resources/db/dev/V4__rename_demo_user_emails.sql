-- DEV ONLY, like V3. The project was renamed from QuickDrop to Glittr, so the demo logins move too.
UPDATE users
SET email = replace(email, '@quickdrop.test', '@glittr.test')
WHERE email IN (
    'customer@quickdrop.test',
    'rider@quickdrop.test',
    'admin@quickdrop.test',
    'staff@quickdrop.test',
    'staff2@quickdrop.test'
);
