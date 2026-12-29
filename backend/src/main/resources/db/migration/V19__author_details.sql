-- ვინ არის ავტორი, რომელ პროგრამასა და კურსზე სწავლობდა ამ ნამუშევრის შექმნისას. საჯარო პასუხში არ ბრუნდება.
-- ნამუშევართან ინახება და არა ავტორთან: კურსი ყოველ წელს იცვლება, ძველ მასალაში კი ძველი უნდა დარჩეს.
-- ოთხივე ცხრილი ერთ Java კლასს იყენებს, ამიტომ სვეტები ყველგანაა.
ALTER TABLE material_author
    ADD COLUMN kind    varchar(10) CHECK (kind IN ('STUDENT', 'LECTURER', 'STAFF')),
    ADD COLUMN program varchar(200),
    ADD COLUMN course  integer CHECK (course BETWEEN 1 AND 6);
ALTER TABLE material_edit_author
    ADD COLUMN kind    varchar(10) CHECK (kind IN ('STUDENT', 'LECTURER', 'STAFF')),
    ADD COLUMN program varchar(200),
    ADD COLUMN course  integer CHECK (course BETWEEN 1 AND 6);
ALTER TABLE material_version_author
    ADD COLUMN kind    varchar(10) CHECK (kind IN ('STUDENT', 'LECTURER', 'STAFF')),
    ADD COLUMN program varchar(200),
    ADD COLUMN course  integer CHECK (course BETWEEN 1 AND 6);
ALTER TABLE news_author
    ADD COLUMN kind    varchar(10) CHECK (kind IN ('STUDENT', 'LECTURER', 'STAFF')),
    ADD COLUMN program varchar(200),
    ADD COLUMN course  integer CHECK (course BETWEEN 1 AND 6);
