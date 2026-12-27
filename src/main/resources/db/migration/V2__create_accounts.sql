CREATE TABLE accounts (

    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    email VARCHAR(254)
        COLLATE utf8mb4_bin
        NOT NULL UNIQUE,

    display_name VARCHAR(80) NOT NULL,

    password_hash VARCHAR(100),

    google_sub VARCHAR(255)
        COLLATE utf8mb4_bin UNIQUE,

    department_id BIGINT,

    enabled BIT(1) NOT NULL DEFAULT b'1',

    session_no BIGINT NOT NULL DEFAULT 0,

    refresh_hash VARCHAR(64) UNIQUE,

    refresh_until TIMESTAMP(6) NULL,

    FOREIGN KEY (department_id)
        REFERENCES departments(id),

    CHECK (
        (password_hash IS NULL) <> (google_sub IS NULL)
    )

) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


CREATE TABLE account_roles (

    account_id BIGINT NOT NULL,

    role_name VARCHAR(32) NOT NULL,

    PRIMARY KEY (account_id, role_name),

    FOREIGN KEY (account_id)
        REFERENCES accounts(id)
        ON DELETE CASCADE

) ENGINE=InnoDB;