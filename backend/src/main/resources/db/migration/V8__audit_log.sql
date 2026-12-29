-- მოქმედებების ისტორია. actor_id ცარიელია, როცა მოქმედება სისტემამ შეასრულა (პირველი ადმინისტრატორი).
CREATE TABLE audit_log (
    id         bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    actor_id   bigint REFERENCES app_user (id),
    action     varchar(20) NOT NULL
        CHECK (action IN ('REQUESTED', 'APPROVED', 'REJECTED', 'ADDED', 'REVOKED', 'RESTORED')),
    user_id    bigint      NOT NULL REFERENCES app_user (id),
    role       varchar(20) NOT NULL CHECK (role IN ('ADMIN', 'EDITOR', 'UPLOADER')),
    created_at timestamptz NOT NULL DEFAULT now()
);
