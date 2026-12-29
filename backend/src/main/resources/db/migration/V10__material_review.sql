-- რედაქტორის გადაწყვეტილება მასალაზე. უარყოფილი საბოლოოა.
ALTER TABLE material
    DROP CONSTRAINT material_status_check,
    ADD CONSTRAINT material_status_check
        CHECK (status IN ('DRAFT', 'PENDING', 'RETURNED', 'REJECTED', 'PUBLISHED', 'DEACTIVATED')),
    ADD COLUMN submitted_at     timestamptz,
    ADD COLUMN decision_comment text,
    ADD COLUMN decided_by       bigint REFERENCES app_user (id),
    ADD COLUMN decided_at       timestamptz;

UPDATE material SET submitted_at = now() WHERE status = 'PENDING';

ALTER TABLE material
    ADD CONSTRAINT material_comment_check CHECK (status NOT IN ('RETURNED', 'REJECTED') OR decision_comment IS NOT NULL);

-- ისტორიაში მასალის ID და სათაური ტექსტადაა: მასალის წაშლის შემდეგაც რჩება.
ALTER TABLE audit_log
    ALTER COLUMN user_id DROP NOT NULL,
    ALTER COLUMN role DROP NOT NULL,
    ADD COLUMN material_public_id varchar(10),
    ADD COLUMN material_title     varchar(200),
    ALTER COLUMN action TYPE varchar(30),
    DROP CONSTRAINT audit_log_action_check,
    ADD CONSTRAINT audit_log_action_check
        CHECK (action IN ('REQUESTED', 'APPROVED', 'REJECTED', 'ADDED', 'REVOKED', 'RESTORED',
                          'MATERIAL_ADDED', 'MATERIAL_EDITED', 'MATERIAL_SUBMITTED', 'MATERIAL_APPROVED',
                          'MATERIAL_RETURNED', 'MATERIAL_REJECTED', 'MATERIAL_PUBLISHED', 'MATERIAL_DEACTIVATED')),
    ADD CONSTRAINT audit_log_subject_check
        CHECK ((user_id IS NOT NULL AND role IS NOT NULL AND material_public_id IS NULL)
            OR (user_id IS NULL AND material_public_id IS NOT NULL AND material_title IS NOT NULL));
