-- ხელმძღვანელი სიებში არ ჩანს, მხოლოდ მასალის გვერდზე.
-- ორივე ცხრილი ერთ Java კლასს იყენებს, ამიტომ სვეტი ორივეშია.
ALTER TABLE material_author ADD COLUMN supervisor BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE news_author ADD COLUMN supervisor BOOLEAN NOT NULL DEFAULT FALSE;
