CREATE TABLE departments (

    id BIGINT NOT NULL AUTO_INCREMENT,

    code VARCHAR(12) NOT NULL,

    name VARCHAR(100) NOT NULL,

    created_at TIMESTAMP(6)
        NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    updated_at TIMESTAMP(6)
        NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6),

    CONSTRAINT pk_departments
        PRIMARY KEY (id),

    CONSTRAINT uq_departments_code
        UNIQUE (code),

    CONSTRAINT ck_departments_code
        CHECK (
            REGEXP_LIKE(
                code,
                '^[A-Z][A-Z0-9]{1,11}$',
                'c'
            )
        ),

    CONSTRAINT ck_departments_name
        CHECK (CHAR_LENGTH(TRIM(name)) > 0)

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_0900_ai_ci;