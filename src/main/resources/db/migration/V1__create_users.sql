CREATE TABLE users (
                       id             bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                       email          varchar(255) NOT NULL UNIQUE CHECK (email = lower(email)),
                       password_hash  varchar(255) NOT NULL,
                       full_name      varchar(150) NOT NULL,
                       active         boolean      NOT NULL DEFAULT true,
                       last_login_at  timestamptz,
                       created_at     timestamptz  NOT NULL DEFAULT now(),
                       updated_at     timestamptz
);

-- several roles per user: SALES + WAREHOUSE for example
CREATE TABLE user_role (
                           user_id bigint      NOT NULL REFERENCES users (id) ON DELETE CASCADE,
                           role    varchar(20) NOT NULL
                               CHECK (role IN ('ADMIN', 'MANAGER', 'ACCOUNTANT', 'SALES', 'PURCHASING', 'WAREHOUSE', 'EMPLOYEE')),
                           PRIMARY KEY (user_id, role)
);