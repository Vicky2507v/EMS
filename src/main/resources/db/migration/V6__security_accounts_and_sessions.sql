CREATE TABLE user_accounts (
                               id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
                               email VARCHAR(254) NOT NULL,
                               password_hash VARCHAR(100) NOT NULL,
                               role VARCHAR(24) NOT NULL,
                               employee_id BIGINT NULL,
                               enabled BOOLEAN NOT NULL DEFAULT TRUE,
                               account_locked BOOLEAN NOT NULL DEFAULT FALSE,
                               token_version INT NOT NULL DEFAULT 0,
                               created_at DATETIME(6) NOT NULL,
                               updated_at DATETIME(6) NOT NULL,
                               CONSTRAINT uk_user_accounts_email UNIQUE (email),
                               CONSTRAINT uk_user_accounts_employee UNIQUE (employee_id),
                               CONSTRAINT fk_user_accounts_employee FOREIGN KEY (employee_id) REFERENCES employee(id) ON DELETE SET NULL,
                               INDEX idx_user_accounts_role_enabled (role, enabled)
) ENGINE=InnoDB;

CREATE TABLE refresh_tokens (
                                id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
                                user_id BIGINT NOT NULL,
                                token_hash CHAR(64) NOT NULL,
                                expires_at DATETIME(6) NOT NULL,
                                revoked BOOLEAN NOT NULL DEFAULT FALSE,
                                created_at DATETIME(6) NOT NULL,
                                CONSTRAINT uk_refresh_tokens_hash UNIQUE (token_hash),
                                CONSTRAINT fk_refresh_tokens_user FOREIGN KEY (user_id) REFERENCES user_accounts(id) ON DELETE CASCADE,
                                INDEX idx_refresh_user_active (user_id, revoked, expires_at)
) ENGINE=InnoDB;

CREATE TABLE password_reset_requests (
                                         id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
                                         user_id BIGINT NOT NULL,
                                         request_id CHAR(36) NOT NULL,
                                         otp_hash CHAR(64) NOT NULL,
                                         expires_at DATETIME(6) NOT NULL,
                                         attempts INT NOT NULL DEFAULT 0,
                                         verified_at DATETIME(6) NULL,
                                         reset_token_hash CHAR(64) NULL,
                                         reset_token_expires_at DATETIME(6) NULL,
                                         consumed_at DATETIME(6) NULL,
                                         created_at DATETIME(6) NOT NULL,
                                         CONSTRAINT uk_password_reset_request_id UNIQUE (request_id),
                                         CONSTRAINT fk_password_reset_user FOREIGN KEY (user_id) REFERENCES user_accounts(id) ON DELETE CASCADE,
                                         INDEX idx_reset_user_created (user_id, created_at)
) ENGINE=InnoDB;
