CREATE TABLE app_user (
    id                bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    first_name        varchar(100) NOT NULL,
    last_name         varchar(100) NOT NULL,
    email             varchar(200) NOT NULL UNIQUE,
    password_hash     varchar(100),
    google_subject    varchar(255) UNIQUE,
    role              varchar(20)  NOT NULL CHECK (role IN ('ADMIN', 'EDITOR', 'UPLOADER')),
    role_state        varchar(20)  NOT NULL
        CHECK (role_state IN ('UNCONFIRMED', 'REQUESTED', 'ACTIVE', 'REJECTED', 'REVOKED')),
    profile_code      varchar(16)  NOT NULL UNIQUE,
    rules_accepted_at timestamptz,
    created_at        timestamptz  NOT NULL DEFAULT now()
);

CREATE TABLE email_token (
    id         bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id    bigint      NOT NULL REFERENCES app_user (id) ON DELETE CASCADE,
    kind       varchar(10) NOT NULL CHECK (kind IN ('CONFIRM', 'RESET')),
    token_hash varchar(64) NOT NULL UNIQUE,
    expires_at timestamptz NOT NULL,
    used_at    timestamptz
);

CREATE INDEX email_token_user ON email_token (user_id);
