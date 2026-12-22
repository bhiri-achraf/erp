CREATE TABLE warehouse (
                           id          bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                           code        varchar(20)  NOT NULL UNIQUE,
                           name        varchar(150) NOT NULL,
                           address     varchar(255),
                           city        varchar(100),
                           active      boolean      NOT NULL DEFAULT true,
                           created_at  timestamptz  NOT NULL DEFAULT now(),
                           updated_at  timestamptz
);

INSERT INTO warehouse (code, name) VALUES ('MAIN', 'Main warehouse');