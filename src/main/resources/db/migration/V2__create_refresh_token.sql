CREATE TABLE refresh_token (
                               id          bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                               user_id     bigint       NOT NULL REFERENCES users (id) ON DELETE CASCADE,
                               token_hash  varchar(64)  NOT NULL UNIQUE,
                               expires_at  timestamptz  NOT NULL,
                               revoked_at  timestamptz,
                               user_agent  varchar(500),
                               ip          varchar(45),
                               created_at  timestamptz  NOT NULL DEFAULT now(),
                               updated_at  timestamptz
);

CREATE INDEX idx_refresh_token_user ON refresh_token (user_id);