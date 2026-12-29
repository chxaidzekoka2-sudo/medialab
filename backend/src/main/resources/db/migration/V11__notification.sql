-- შეტყობინება პანელში და მისი წერილის მდგომარეობა. SKIPPED: მეილი მიერთებული არ იყო ან წერილი აღარ არის საჭირო.
CREATE TABLE notification (
    id                 bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id            bigint      NOT NULL REFERENCES app_user (id),
    kind               varchar(20) NOT NULL
        CHECK (kind IN ('MATERIAL_SUBMITTED', 'MATERIAL_APPROVED', 'MATERIAL_RETURNED', 'MATERIAL_REJECTED',
                        'ROLE_REQUESTED', 'ROLE_APPROVED', 'ROLE_REJECTED')),
    material_public_id varchar(10),
    material_title     varchar(200),
    person_name        varchar(201),
    created_at         timestamptz NOT NULL DEFAULT now(),
    read_at            timestamptz,
    email_status       varchar(10) NOT NULL CHECK (email_status IN ('PENDING', 'SENT', 'FAILED', 'SKIPPED')),
    email_attempts     integer     NOT NULL DEFAULT 0,
    email_next_at      timestamptz NOT NULL DEFAULT now()
);

CREATE INDEX notification_user_idx ON notification (user_id, id DESC);
CREATE INDEX notification_email_idx ON notification (email_next_at) WHERE email_status = 'PENDING';
