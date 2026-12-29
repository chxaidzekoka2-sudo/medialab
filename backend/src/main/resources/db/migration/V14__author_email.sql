-- ავტორის SEU-ს მეილი: ნამუშევარს მის პროფილთან აკავშირებს. საჯარო პასუხში არ ბრუნდება.
ALTER TABLE author ADD COLUMN email varchar(200);
CREATE INDEX author_email_idx ON author (email) WHERE email IS NOT NULL;
CREATE INDEX material_author_author_idx ON material_author (author_id);
