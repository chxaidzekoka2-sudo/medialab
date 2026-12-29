-- გამოქვეყნებული მასალის წინა ვერსიები. ჩანაწერი ჩნდება მაშინ, როცა ვერსიას ახალი ცვლის.
CREATE TABLE material_version (
    id               bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    material_id      bigint       NOT NULL REFERENCES material (id) ON DELETE CASCADE,
    number           integer      NOT NULL CHECK (number > 0),
    replaced_by      bigint       NOT NULL REFERENCES app_user (id),
    replaced_at      timestamptz  NOT NULL,
    title            varchar(200) NOT NULL,
    description      text         NOT NULL,
    academic_year    integer      NOT NULL,
    semester         varchar(10)  NOT NULL CHECK (semester IN ('FALL', 'SPRING')),
    cover_url        varchar(500),
    duration_seconds integer,
    photo_count      integer,
    audio_url        varchar(500),
    transcript       text,
    video_url        varchar(500),
    pdf_url          varchar(500),
    body             text,
    UNIQUE (material_id, number)
);

CREATE TABLE material_version_author (
    version_id bigint       NOT NULL REFERENCES material_version (id) ON DELETE CASCADE,
    author_id  bigint       NOT NULL REFERENCES author (id),
    role       varchar(100) NOT NULL,
    supervisor boolean      NOT NULL DEFAULT FALSE,
    position   integer      NOT NULL,
    PRIMARY KEY (version_id, position)
);

CREATE TABLE material_version_photo (
    version_id bigint       NOT NULL REFERENCES material_version (id) ON DELETE CASCADE,
    position   integer      NOT NULL CHECK (position BETWEEN 1 AND 60),
    url        varchar(500) NOT NULL,
    PRIMARY KEY (version_id, position)
);
