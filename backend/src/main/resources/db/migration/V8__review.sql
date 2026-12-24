-- ვინ დაამატა მასალა, რედაქტორის გადაწყვეტილება და გამოქვეყნებულ მასალაზე ღია მოთხოვნა (BRD 7, TD-18.2).
ALTER TABLE material
    ADD COLUMN created_by       bigint REFERENCES app_user (id) ON DELETE SET NULL,
    ADD COLUMN submitted_at     timestamptz,
    ADD COLUMN decision_comment text,
    ADD COLUMN decided_by       bigint REFERENCES app_user (id) ON DELETE SET NULL,
    ADD COLUMN decided_at       timestamptz,
    -- გამოქვეყნებულ მასალაზე ერთდროულად ერთი მოთხოვნაა.
    ADD COLUMN request_kind     varchar(12) CHECK (request_kind IN ('EDIT', 'DEACTIVATE', 'DELETE')),
    ADD COLUMN requested_at     timestamptz,
    -- შესწორება (MaterialRequest, JSON). საიტზე მანამდე ძველი ვერსია ჩანს.
    ADD COLUMN revision         text,
    ADD CHECK (request_kind IS NULL OR requested_at IS NOT NULL),
    ADD CHECK ((request_kind = 'EDIT') = (revision IS NOT NULL));

ALTER TABLE material DROP CONSTRAINT material_status_check;
ALTER TABLE material ADD CONSTRAINT material_status_check
    CHECK (status IN ('DRAFT', 'PENDING', 'RETURNED', 'REJECTED', 'PUBLISHED', 'DEACTIVATED'));

CREATE INDEX material_created_by_idx ON material (created_by);
CREATE INDEX material_queue_idx ON material (submitted_at) WHERE status = 'PENDING';
CREATE INDEX material_request_idx ON material (requested_at) WHERE request_kind IS NOT NULL;

-- მოქმედებების ისტორია (BRD 7): ვინ, რა, როდის. წაშლილი მასალის სათაურიც რჩება.
CREATE TABLE history (
    id                 bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    at                 timestamptz  NOT NULL DEFAULT now(),
    actor_id           bigint REFERENCES app_user (id) ON DELETE SET NULL,
    actor_name         varchar(200) NOT NULL,
    action             varchar(30)  NOT NULL,
    material_public_id varchar(10),
    material_title     varchar(200),
    target_user_id     bigint REFERENCES app_user (id) ON DELETE SET NULL,
    target_name        varchar(200),
    comment            text
);

CREATE INDEX history_at_idx ON history (at DESC, id DESC);

-- პანელის შეტყობინებები. ელფოსტით იგივე იგზავნება.
CREATE TABLE notification (
    id                 bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id            bigint       NOT NULL REFERENCES app_user (id) ON DELETE CASCADE,
    action             varchar(30)  NOT NULL,
    material_public_id varchar(10),
    material_title     varchar(200),
    comment            text,
    created_at         timestamptz  NOT NULL DEFAULT now(),
    read_at            timestamptz
);

CREATE INDEX notification_user_idx ON notification (user_id, created_at DESC);
