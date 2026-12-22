CREATE TABLE section (
    code     varchar(20)  PRIMARY KEY,
    brand    varchar(100) NOT NULL,
    name_ge  varchar(100) NOT NULL,
    position integer      NOT NULL
);

INSERT INTO section (code, brand, name_ge, position) VALUES
    ('PRINT_MEDIA', 'SEU Print Media', 'გადაფურცლე', 1),
    ('ON_AIR',      'SEU On Air',      'მოუსმინე',   2),
    ('TV',          'SEU TV',          'უყურე',      3),
    ('FRAME',       'SEU Frame',       'კადრი',      4);

CREATE TABLE author (
    id         bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    first_name varchar(100) NOT NULL,
    last_name  varchar(100) NOT NULL
);

CREATE TABLE material (
    id               bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    public_id        varchar(10)  NOT NULL UNIQUE,
    section_code     varchar(20)  NOT NULL REFERENCES section (code),
    title            varchar(200) NOT NULL,
    description      text         NOT NULL,
    academic_year    integer      NOT NULL,
    semester         varchar(10)  NOT NULL CHECK (semester IN ('FALL', 'SPRING')),
    status           varchar(20)  NOT NULL
        CHECK (status IN ('DRAFT', 'PENDING', 'RETURNED', 'PUBLISHED', 'DEACTIVATED')),
    published_at     timestamptz,
    cover_url        varchar(500),
    duration_seconds integer CHECK (duration_seconds > 0),
    photo_count      integer CHECK (photo_count > 0),
    CHECK (status <> 'PUBLISHED' OR published_at IS NOT NULL)
);

CREATE INDEX material_published_idx ON material (published_at DESC, id DESC) WHERE status = 'PUBLISHED';

CREATE TABLE material_author (
    material_id bigint       NOT NULL REFERENCES material (id) ON DELETE CASCADE,
    author_id   bigint       NOT NULL REFERENCES author (id),
    role        varchar(100) NOT NULL,
    position    integer      NOT NULL,
    PRIMARY KEY (material_id, position)
);
