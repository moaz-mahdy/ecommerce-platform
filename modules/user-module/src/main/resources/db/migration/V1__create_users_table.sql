CREATE SCHEMA IF NOT EXISTS user_schema;

CREATE TABLE user_schema.users
(
    id                            VARCHAR(36) PRIMARY KEY,

    first_name                    VARCHAR(50)         NOT NULL,
    last_name                     VARCHAR(50)         NOT NULL,
    email                         VARCHAR(100) UNIQUE NOT NULL,
    phone_country_code            VARCHAR(10),
    phone_number                  VARCHAR(20),
    password_hash                 VARCHAR(255)        NOT NULL,

    roles                         VARCHAR(255)        NOT NULL,

    status                        VARCHAR(50)         NOT NULL,

    verification_token            VARCHAR(255),
    verification_token_expires_at TIMESTAMP,

    last_login_at                 TIMESTAMP,

    created_at                    TIMESTAMP           NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by                    VARCHAR(100),
    updated_at                    TIMESTAMP,
    updated_by                    VARCHAR(100),
    version                       BIGINT              NOT NULL DEFAULT 0,

    CONSTRAINT chk_status CHECK (status IN ('PENDING_VERIFICATION', 'ACTIVE', 'SUSPENDED', 'BLOCKED'))
);

CREATE UNIQUE INDEX idx_users_email ON user_schema.users (email);
CREATE INDEX idx_users_verification_token ON user_schema.users (verification_token);
CREATE INDEX idx_users_status ON user_schema.users (status);

-- Comments for documentation
COMMENT
ON TABLE user_schema.users IS 'User accounts table';
COMMENT
ON COLUMN user_schema.users.email IS 'Unique email address';
COMMENT
ON COLUMN user_schema.users.password_hash IS 'BCrypt hashed password';
COMMENT
ON COLUMN user_schema.users.roles IS 'Comma-separated roles (e.g., CUSTOMER,VENDOR)';
COMMENT
ON COLUMN user_schema.users.verification_token IS 'Token for email verification';