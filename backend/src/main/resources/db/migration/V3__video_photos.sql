ALTER TABLE material ADD COLUMN video_url varchar(500) CHECK (video_url LIKE 'https://%');

-- ფოტორეპორტაჟის ფოტოები ატვირთვის თანმიმდევრობით.
CREATE TABLE material_photo (
    material_id bigint       NOT NULL REFERENCES material (id) ON DELETE CASCADE,
    position    integer      NOT NULL CHECK (position BETWEEN 1 AND 60),
    url         varchar(500) NOT NULL,
    PRIMARY KEY (material_id, position)
);
