-- საიტის დოკუმენტები (BRD 11, TD-18.8): წესები და სარედაქციო პოლიტიკა, PDF. თითო კოდზე ერთი ფაილი.
CREATE TABLE site_document (
    code        varchar(30)  PRIMARY KEY CHECK (code IN ('RULES', 'EDITORIAL_POLICY')),
    file_url    varchar(500) NOT NULL,
    updated_at  timestamptz  NOT NULL
);
