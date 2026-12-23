CREATE TABLE news (
    id            bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    public_id     varchar(10)  NOT NULL UNIQUE,
    title         varchar(200) NOT NULL,
    body          text         NOT NULL,
    image_url     varchar(500),
    academic_year integer      NOT NULL,
    semester      varchar(10)  NOT NULL CHECK (semester IN ('FALL', 'SPRING')),
    status        varchar(20)  NOT NULL CHECK (status IN ('DRAFT', 'PUBLISHED', 'DEACTIVATED')),
    published_at  timestamptz,
    CHECK (status <> 'PUBLISHED' OR published_at IS NOT NULL)
);

CREATE INDEX news_published_idx ON news (published_at DESC, id DESC) WHERE status = 'PUBLISHED';

CREATE TABLE news_author (
    news_id   bigint       NOT NULL REFERENCES news (id) ON DELETE CASCADE,
    author_id bigint       NOT NULL REFERENCES author (id),
    role      varchar(100) NOT NULL,
    position  integer      NOT NULL,
    PRIMARY KEY (news_id, position)
);

-- „ჩვენ შესახებ“ და „კონტაქტი“, ორ ენაზე.
CREATE TABLE info_page (
    code   varchar(20)  NOT NULL CHECK (code IN ('about', 'contact')),
    locale varchar(2)   NOT NULL CHECK (locale IN ('ge', 'en')),
    title  varchar(200) NOT NULL,
    body   text         NOT NULL,
    PRIMARY KEY (code, locale)
);
