CREATE TABLE department (
                            id          bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                            code        varchar(20)  NOT NULL UNIQUE,
                            name        varchar(150) NOT NULL,
                            parent_id   bigint REFERENCES department (id) ON DELETE RESTRICT,
                            manager_id  bigint,  -- foreign key added below, once employee exists
                            active      boolean      NOT NULL DEFAULT true,
                            created_at  timestamptz  NOT NULL DEFAULT now(),
                            updated_at  timestamptz,

                            CONSTRAINT chk_department_not_own_parent CHECK (parent_id <> id)
);

CREATE TABLE employee (
                          id                bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                          employee_number   varchar(20)   NOT NULL UNIQUE,
                          first_name        varchar(100)  NOT NULL,
                          last_name         varchar(100)  NOT NULL,
                          email             varchar(255)  UNIQUE CHECK (email = lower(email)),
                          phone             varchar(30),
                          job_title         varchar(150)  NOT NULL,
                          department_id     bigint        NOT NULL REFERENCES department (id) ON DELETE RESTRICT,
                          manager_id        bigint REFERENCES employee (id) ON DELETE SET NULL,
                          hire_date         date          NOT NULL,
                          termination_date  date,
                          base_salary       numeric(15,3) NOT NULL DEFAULT 0 CHECK (base_salary >= 0),
                          status            varchar(20)   NOT NULL DEFAULT 'ACTIVE'
                              CHECK (status IN ('ACTIVE', 'ON_LEAVE', 'TERMINATED')),
                          created_at        timestamptz   NOT NULL DEFAULT now(),
                          updated_at        timestamptz,

                          CONSTRAINT chk_employee_not_own_manager CHECK (manager_id <> id),
                          CONSTRAINT chk_employee_dates           CHECK (termination_date IS NULL OR termination_date >= hire_date),
    -- a terminated employee must have a termination date
                          CONSTRAINT chk_employee_terminated      CHECK (status <> 'TERMINATED' OR termination_date IS NOT NULL)
);

CREATE INDEX idx_employee_department ON employee (department_id);
CREATE INDEX idx_employee_manager    ON employee (manager_id);

ALTER TABLE department
    ADD CONSTRAINT fk_department_manager FOREIGN KEY (manager_id) REFERENCES employee (id) ON DELETE SET NULL;

-- the person behind a login (optional, and one login per employee)
ALTER TABLE users
    ADD COLUMN employee_id bigint UNIQUE REFERENCES employee (id) ON DELETE SET NULL;