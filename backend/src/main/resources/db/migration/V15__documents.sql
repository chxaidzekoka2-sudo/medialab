-- „წესები და უფლებები“ და „სარედაქციო პოლიტიკა“. ყოველი ატვირთვა ახალი ჩანაწერია, მოქმედებს ბოლო.
CREATE TABLE document (
    id          bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    kind        varchar(20)  NOT NULL CHECK (kind IN ('RULES', 'EDITORIAL_POLICY')),
    url         varchar(500) NOT NULL,
    uploaded_by bigint       NOT NULL REFERENCES app_user (id),
    uploaded_at timestamptz  NOT NULL
);

CREATE INDEX document_kind_idx ON document (kind, id);
