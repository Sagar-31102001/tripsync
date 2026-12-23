CREATE TABLE refresh_tokens
(

    id                     BIGINT       NOT NULL AUTO_INCREMENT,
    token_hash             VARCHAR(64)  NOT NULL,
    user_id                BIGINT       NOT NULL,
    expires_at             TIMESTAMP(6) NOT NULL,
    created_at             TIMESTAMP(6) NOT NULL,
    revoked_at             TIMESTAMP(6) NULL,
    replaced_by_token_hash VARCHAR(64) NULL,

    CONSTRAINT pk_refresh_tokens PRIMARY KEY (id),
    CONSTRAINT uk_refresh_token_hash UNIQUE (token_hash),

    CONSTRAINT fk_refresh_token_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,

    INDEX                  idx_refresh_token_user (user_id),

    INDEX                  idx_refresh_token_expiry (expires_at)

);