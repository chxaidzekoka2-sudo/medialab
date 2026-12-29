-- გამოქვეყნებული მასალის შესწორება: დამტკიცებამდე საიტი material-ის ჩანაწერს აჩვენებს.
CREATE TABLE material_edit (
    id               bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    material_id      bigint       NOT NULL UNIQUE REFERENCES material (id) ON DELETE CASCADE,
    status           varchar(20)  NOT NULL CHECK (status IN ('DRAFT', 'PENDING', 'RETURNED', 'REJECTED')),
    submitted_at     timestamptz,
    decision_comment text,
    title            varchar(200) NOT NULL,
    description      text         NOT NULL,
    academic_year    integer      NOT NULL,
    semester         varchar(10)  NOT NULL CHECK (semester IN ('FALL', 'SPRING')),
    cover_url        varchar(500),
    duration_seconds integer CHECK (duration_seconds > 0),
    photo_count      integer CHECK (photo_count > 0),
    audio_url        varchar(500) CHECK (audio_url LIKE 'https://%'),
    transcript       text,
    video_url        varchar(500) CHECK (video_url LIKE 'https://%'),
    pdf_url          varchar(500) CHECK (pdf_url LIKE '/%' OR pdf_url LIKE 'https://%'),
    CHECK (status <> 'PENDING' OR submitted_at IS NOT NULL),
    CHECK (status NOT IN ('RETURNED', 'REJECTED') OR decision_comment IS NOT NULL)
);

CREATE TABLE material_edit_author (
    edit_id    bigint       NOT NULL REFERENCES material_edit (id) ON DELETE CASCADE,
    author_id  bigint       NOT NULL REFERENCES author (id),
    role       varchar(100) NOT NULL,
    supervisor boolean      NOT NULL DEFAULT FALSE,
    position   integer      NOT NULL,
    PRIMARY KEY (edit_id, position)
);

CREATE TABLE material_edit_photo (
    edit_id  bigint       NOT NULL REFERENCES material_edit (id) ON DELETE CASCADE,
    position integer      NOT NULL CHECK (position BETWEEN 1 AND 60),
    url      varchar(500) NOT NULL,
    PRIMARY KEY (edit_id, position)
);

-- მოხსნის ან წაშლის მოთხოვნა. decision_comment ცარიელია, სანამ მოთხოვნა ელოდება; ივსება დაბრუნებისას.
CREATE TABLE material_removal (
    id               bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    material_id      bigint      NOT NULL UNIQUE REFERENCES material (id) ON DELETE CASCADE,
    kind             varchar(10) NOT NULL CHECK (kind IN ('DEACTIVATE', 'DELETE')),
    requested_at     timestamptz NOT NULL,
    decision_comment text
);

ALTER TABLE audit_log
    DROP CONSTRAINT audit_log_action_check,
    ADD CONSTRAINT audit_log_action_check
        CHECK (action IN ('REQUESTED', 'APPROVED', 'REJECTED', 'ADDED', 'REVOKED', 'RESTORED',
                          'MATERIAL_ADDED', 'MATERIAL_EDITED', 'MATERIAL_SUBMITTED', 'MATERIAL_APPROVED',
                          'MATERIAL_RETURNED', 'MATERIAL_REJECTED', 'MATERIAL_PUBLISHED', 'MATERIAL_DEACTIVATED',
                          'MATERIAL_DELETED', 'EDIT_SAVED', 'EDIT_SUBMITTED', 'EDIT_APPROVED', 'EDIT_RETURNED',
                          'EDIT_REJECTED', 'DEACTIVATE_REQUESTED', 'DEACTIVATE_RETURNED', 'DELETE_REQUESTED',
                          'DELETE_RETURNED'));

ALTER TABLE notification
    DROP CONSTRAINT notification_kind_check,
    ADD CONSTRAINT notification_kind_check
        CHECK (kind IN ('MATERIAL_SUBMITTED', 'MATERIAL_APPROVED', 'MATERIAL_RETURNED', 'MATERIAL_REJECTED',
                        'EDIT_SUBMITTED', 'EDIT_APPROVED', 'EDIT_RETURNED', 'EDIT_REJECTED',
                        'DEACTIVATE_REQUESTED', 'DEACTIVATE_APPROVED', 'DEACTIVATE_RETURNED',
                        'DELETE_REQUESTED', 'DELETE_APPROVED', 'DELETE_RETURNED',
                        'ROLE_REQUESTED', 'ROLE_APPROVED', 'ROLE_REJECTED'));
