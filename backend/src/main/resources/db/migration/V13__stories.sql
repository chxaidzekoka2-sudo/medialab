-- SEU Stories: მეხუთე, დანარჩენებისგან გამიჯნული განყოფილება. ნამუშევარი თვითონ ტექსტია.
INSERT INTO section (code, brand, name_ge, position) VALUES ('STORIES', 'SEU Stories', 'წაიკითხე', 5);

ALTER TABLE material ADD COLUMN body text;
ALTER TABLE material_edit ADD COLUMN body text;
