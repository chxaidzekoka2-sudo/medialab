ALTER TABLE material
    ADD COLUMN audio_url  varchar(500) CHECK (audio_url LIKE 'https://%'),
    ADD COLUMN transcript text;
