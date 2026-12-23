-- VIEWER reads everything and changes nothing: the public demo account
ALTER TABLE user_role DROP CONSTRAINT user_role_role_check;
ALTER TABLE user_role ADD CONSTRAINT user_role_role_check
    CHECK (role IN ('ADMIN', 'MANAGER', 'ACCOUNTANT', 'SALES', 'PURCHASING', 'WAREHOUSE', 'EMPLOYEE', 'VIEWER'));
