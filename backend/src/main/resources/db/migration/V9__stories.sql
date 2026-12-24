-- SEU Stories (წაიკითხე): ვებგვერდისთვის დაწერილი სტატიები (BRD 3, TD-18.4). ცალკე გვერდია, მთავარ ნაკადში არ ერევა.
INSERT INTO section (code, brand, name_ge, position) VALUES ('STORIES', 'SEU Stories', 'წაიკითხე', 5);

-- სტატიის ტექსტი: უბრალო ტექსტი, აბზაცები ცარიელი ხაზით.
ALTER TABLE material ADD COLUMN body text;
