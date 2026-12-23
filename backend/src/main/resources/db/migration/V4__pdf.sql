-- ჟურნალის ან გაზეთის ნომრის PDF: საიტის შიდა გზა ან https ბმული.
ALTER TABLE material ADD COLUMN pdf_url varchar(500) CHECK (pdf_url LIKE '/%' OR pdf_url LIKE 'https://%');
