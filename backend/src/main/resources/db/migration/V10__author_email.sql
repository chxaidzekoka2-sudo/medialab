-- ავტორის SEU-ს მეილი (TD-18.5): ამ მეილის მომხმარებლის პროფილში მასალა ჩანს. საჯარო პასუხში არ ბრუნდება.
ALTER TABLE author ADD COLUMN email varchar(254);
CREATE INDEX author_email_idx ON author (email) WHERE email IS NOT NULL;
