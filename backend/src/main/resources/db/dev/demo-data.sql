-- გამოგონილი სატესტო მასალები. მხოლოდ DEMO_DATA=true-ზე.
INSERT INTO author (first_name, last_name) SELECT 'ნინო', 'ბერიძე' WHERE NOT EXISTS (SELECT 1 FROM author WHERE first_name = 'ნინო' AND last_name = 'ბერიძე');
INSERT INTO author (first_name, last_name) SELECT 'ლუკა', 'მამალაძე' WHERE NOT EXISTS (SELECT 1 FROM author WHERE first_name = 'ლუკა' AND last_name = 'მამალაძე');
INSERT INTO author (first_name, last_name) SELECT 'თამარ', 'ქავთარაძე' WHERE NOT EXISTS (SELECT 1 FROM author WHERE first_name = 'თამარ' AND last_name = 'ქავთარაძე');
INSERT INTO author (first_name, last_name) SELECT 'სალომე', 'წიკლაური' WHERE NOT EXISTS (SELECT 1 FROM author WHERE first_name = 'სალომე' AND last_name = 'წიკლაური');
INSERT INTO author (first_name, last_name) SELECT 'ეკა', 'ნადირაძე' WHERE NOT EXISTS (SELECT 1 FROM author WHERE first_name = 'ეკა' AND last_name = 'ნადირაძე');
INSERT INTO author (first_name, last_name) SELECT 'ანა', 'ხუციშვილი' WHERE NOT EXISTS (SELECT 1 FROM author WHERE first_name = 'ანა' AND last_name = 'ხუციშვილი');
INSERT INTO author (first_name, last_name) SELECT 'ირაკლი', 'ჩხეიძე' WHERE NOT EXISTS (SELECT 1 FROM author WHERE first_name = 'ირაკლი' AND last_name = 'ჩხეიძე');
INSERT INTO author (first_name, last_name) SELECT 'ბექა', 'ტყეშელაშვილი' WHERE NOT EXISTS (SELECT 1 FROM author WHERE first_name = 'ბექა' AND last_name = 'ტყეშელაშვილი');
INSERT INTO author (first_name, last_name) SELECT 'ნიკა', 'ჯაფარიძე' WHERE NOT EXISTS (SELECT 1 FROM author WHERE first_name = 'ნიკა' AND last_name = 'ჯაფარიძე');
INSERT INTO author (first_name, last_name) SELECT 'გიორგი', 'კაპანაძე' WHERE NOT EXISTS (SELECT 1 FROM author WHERE first_name = 'გიორგი' AND last_name = 'კაპანაძე');
INSERT INTO author (first_name, last_name) SELECT 'მარიამ', 'ლომიძე' WHERE NOT EXISTS (SELECT 1 FROM author WHERE first_name = 'მარიამ' AND last_name = 'ლომიძე');

INSERT INTO material (public_id, section_code, title, description, academic_year, semester, status, published_at, duration_seconds, photo_count)
VALUES ('night00001', 'ON_AIR', 'ქალაქი, რომელიც არ იძინებს: ღამის ბაზრობები', 'სატესტო აღწერა.', 2026, 'FALL', 'PUBLISHED', '2026-12-12T12:00:00+04:00', 860, NULL)
ON CONFLICT (public_id) DO NOTHING;
INSERT INTO material_author (material_id, author_id, role, position)
SELECT m.id, a.id, 'ჟურნალისტი', 1 FROM material m, author a WHERE m.public_id = 'night00001' AND a.first_name = 'ნინო' AND a.last_name = 'ბერიძე'
ON CONFLICT DO NOTHING;
INSERT INTO material_author (material_id, author_id, role, position)
SELECT m.id, a.id, 'მემონტაჟე', 2 FROM material m, author a WHERE m.public_id = 'night00001' AND a.first_name = 'ლუკა' AND a.last_name = 'მამალაძე'
ON CONFLICT DO NOTHING;

INSERT INTO material (public_id, section_code, title, description, academic_year, semester, status, published_at, duration_seconds, photo_count)
VALUES ('news000007', 'TV', 'სტუდენტური ამბები, გამოშვება №7', 'სატესტო აღწერა.', 2026, 'FALL', 'PUBLISHED', '2026-12-10T12:00:00+04:00', 1325, NULL)
ON CONFLICT (public_id) DO NOTHING;
INSERT INTO material_author (material_id, author_id, role, position)
SELECT m.id, a.id, 'ჟურნალისტი', 1 FROM material m, author a WHERE m.public_id = 'news000007' AND a.first_name = 'თამარ' AND a.last_name = 'ქავთარაძე'
ON CONFLICT DO NOTHING;

INSERT INTO material (public_id, section_code, title, description, academic_year, semester, status, published_at, duration_seconds, photo_count)
VALUES ('batumi0001', 'FRAME', 'ბათუმი ზამთარში', 'სატესტო აღწერა.', 2026, 'FALL', 'PUBLISHED', '2026-12-08T12:00:00+04:00', NULL, 24)
ON CONFLICT (public_id) DO NOTHING;
INSERT INTO material_author (material_id, author_id, role, position)
SELECT m.id, a.id, 'ფოტოგრაფი', 1 FROM material m, author a WHERE m.public_id = 'batumi0001' AND a.first_name = 'სალომე' AND a.last_name = 'წიკლაური'
ON CONFLICT DO NOTHING;

INSERT INTO material (public_id, section_code, title, description, academic_year, semester, status, published_at, duration_seconds, photo_count)
VALUES ('kvali00003', 'PRINT_MEDIA', '„კვალი“, ნომერი 3', 'სატესტო აღწერა.', 2026, 'FALL', 'PUBLISHED', '2026-12-05T12:00:00+04:00', NULL, NULL)
ON CONFLICT (public_id) DO NOTHING;
INSERT INTO material_author (material_id, author_id, role, position)
SELECT m.id, a.id, 'რედაქტორი', 1 FROM material m, author a WHERE m.public_id = 'kvali00003' AND a.first_name = 'ეკა' AND a.last_name = 'ნადირაძე'
ON CONFLICT DO NOTHING;

INSERT INTO material (public_id, section_code, title, description, academic_year, semester, status, published_at, duration_seconds, photo_count)
VALUES ('podcast001', 'ON_AIR', 'პოდკასტი „პირველი კურსი“: რა არავინ გვითხრა', 'სატესტო აღწერა.', 2026, 'FALL', 'PUBLISHED', '2026-12-01T12:00:00+04:00', 1908, NULL)
ON CONFLICT (public_id) DO NOTHING;
INSERT INTO material_author (material_id, author_id, role, position)
SELECT m.id, a.id, 'ჟურნალისტი', 1 FROM material m, author a WHERE m.public_id = 'podcast001' AND a.first_name = 'ანა' AND a.last_name = 'ხუციშვილი'
ON CONFLICT DO NOTHING;

INSERT INTO material (public_id, section_code, title, description, academic_year, semester, status, published_at, duration_seconds, photo_count)
VALUES ('craft00001', 'TV', 'ხელოსნები ძველ თბილისში', 'სატესტო აღწერა.', 2026, 'FALL', 'PUBLISHED', '2026-11-27T12:00:00+04:00', 552, NULL)
ON CONFLICT (public_id) DO NOTHING;
INSERT INTO material_author (material_id, author_id, role, position)
SELECT m.id, a.id, 'ჟურნალისტი', 1 FROM material m, author a WHERE m.public_id = 'craft00001' AND a.first_name = 'ნინო' AND a.last_name = 'ბერიძე'
ON CONFLICT DO NOTHING;
INSERT INTO material_author (material_id, author_id, role, position)
SELECT m.id, a.id, 'ოპერატორი', 2 FROM material m, author a WHERE m.public_id = 'craft00001' AND a.first_name = 'ირაკლი' AND a.last_name = 'ჩხეიძე'
ON CONFLICT DO NOTHING;

INSERT INTO material (public_id, section_code, title, description, academic_year, semester, status, published_at, duration_seconds, photo_count)
VALUES ('metro00001', 'FRAME', 'ერთი დღე მეტროში', 'სატესტო აღწერა.', 2026, 'FALL', 'PUBLISHED', '2026-11-24T12:00:00+04:00', NULL, 18)
ON CONFLICT (public_id) DO NOTHING;
INSERT INTO material_author (material_id, author_id, role, position)
SELECT m.id, a.id, 'ფოტოგრაფი', 1 FROM material m, author a WHERE m.public_id = 'metro00001' AND a.first_name = 'ბექა' AND a.last_name = 'ტყეშელაშვილი'
ON CONFLICT DO NOTHING;

INSERT INTO material (public_id, section_code, title, description, academic_year, semester, status, published_at, duration_seconds, photo_count)
VALUES ('campus0001', 'PRINT_MEDIA', '„კამპუსი“, ნოემბრის ნომერი', 'სატესტო აღწერა.', 2026, 'FALL', 'PUBLISHED', '2026-11-20T12:00:00+04:00', NULL, NULL)
ON CONFLICT (public_id) DO NOTHING;
INSERT INTO material_author (material_id, author_id, role, position)
SELECT m.id, a.id, 'რედაქტორი', 1 FROM material m, author a WHERE m.public_id = 'campus0001' AND a.first_name = 'ნიკა' AND a.last_name = 'ჯაფარიძე'
ON CONFLICT DO NOTHING;

INSERT INTO material (public_id, section_code, title, description, academic_year, semester, status, published_at, duration_seconds, photo_count)
VALUES ('library001', 'ON_AIR', 'ბიბლიოთეკა ღამით', 'სატესტო აღწერა.', 2026, 'FALL', 'PUBLISHED', '2026-11-18T12:00:00+04:00', 400, NULL)
ON CONFLICT (public_id) DO NOTHING;
INSERT INTO material_author (material_id, author_id, role, position)
SELECT m.id, a.id, 'ჟურნალისტი', 1 FROM material m, author a WHERE m.public_id = 'library001' AND a.first_name = 'გიორგი' AND a.last_name = 'კაპანაძე'
ON CONFLICT DO NOTHING;

INSERT INTO material (public_id, section_code, title, description, academic_year, semester, status, published_at, duration_seconds, photo_count)
VALUES ('debate0001', 'TV', 'დებატები: ციფრული წიგნიერება', 'სატესტო აღწერა.', 2026, 'FALL', 'PUBLISHED', '2026-11-15T12:00:00+04:00', 1650, NULL)
ON CONFLICT (public_id) DO NOTHING;
INSERT INTO material_author (material_id, author_id, role, position)
SELECT m.id, a.id, 'ჟურნალისტი', 1 FROM material m, author a WHERE m.public_id = 'debate0001' AND a.first_name = 'მარიამ' AND a.last_name = 'ლომიძე'
ON CONFLICT DO NOTHING;

INSERT INTO material (public_id, section_code, title, description, academic_year, semester, status, published_at, duration_seconds, photo_count)
VALUES ('market0001', 'FRAME', 'ხალხი და ბაზარი', 'სატესტო აღწერა.', 2026, 'FALL', 'PUBLISHED', '2026-11-12T12:00:00+04:00', NULL, 36)
ON CONFLICT (public_id) DO NOTHING;
INSERT INTO material_author (material_id, author_id, role, position)
SELECT m.id, a.id, 'ფოტოგრაფი', 1 FROM material m, author a WHERE m.public_id = 'market0001' AND a.first_name = 'ნინო' AND a.last_name = 'ბერიძე'
ON CONFLICT DO NOTHING;

INSERT INTO material (public_id, section_code, title, description, academic_year, semester, status, published_at, duration_seconds, photo_count)
VALUES ('draft00001', 'ON_AIR', 'მონახაზი: საჯაროდ არ ჩანს', 'სატესტო აღწერა.', 2026, 'FALL', 'DRAFT', NULL, 300, NULL)
ON CONFLICT (public_id) DO NOTHING;
INSERT INTO material_author (material_id, author_id, role, position)
SELECT m.id, a.id, 'ჟურნალისტი', 1 FROM material m, author a WHERE m.public_id = 'draft00001' AND a.first_name = 'ანა' AND a.last_name = 'ხუციშვილი'
ON CONFLICT DO NOTHING;

-- ყდები (დიზაინიდან ამოჭრილი)
UPDATE material SET cover_url = '/demo/night00001.jpg' WHERE public_id = 'night00001';
UPDATE material SET cover_url = '/demo/news000007.jpg' WHERE public_id = 'news000007';
UPDATE material SET cover_url = '/demo/batumi0001.jpg' WHERE public_id = 'batumi0001';
UPDATE material SET cover_url = '/demo/kvali00003.jpg' WHERE public_id = 'kvali00003';
UPDATE material SET cover_url = '/demo/podcast001.jpg' WHERE public_id = 'podcast001';
UPDATE material SET cover_url = '/demo/craft00001.jpg' WHERE public_id = 'craft00001';
UPDATE material SET cover_url = '/demo/metro00001.jpg' WHERE public_id = 'metro00001';
UPDATE material SET cover_url = '/demo/campus0001.jpg' WHERE public_id = 'campus0001';
UPDATE material SET cover_url = '/demo/library001.jpg' WHERE public_id = 'library001';
UPDATE material SET cover_url = '/demo/debate0001.jpg' WHERE public_id = 'debate0001';
UPDATE material SET cover_url = '/demo/market0001.jpg' WHERE public_id = 'market0001';

INSERT INTO material (public_id, section_code, title, description, academic_year, semester, status, published_at, duration_seconds)
VALUES ('older00001', 'ON_AIR', 'გაცვლითი სემესტრი ლისაბონში', 'სატესტო აღწერა.', 2026, 'FALL', 'PUBLISHED', '2026-11-09T12:00:00+04:00', 665)
ON CONFLICT (public_id) DO NOTHING;
INSERT INTO material_author (material_id, author_id, role, position)
SELECT m.id, a.id, 'ჟურნალისტი', 1 FROM material m, author a WHERE m.public_id = 'older00001' AND a.first_name = 'ეკა' AND a.last_name = 'ნადირაძე'
ON CONFLICT DO NOTHING;

INSERT INTO material (public_id, section_code, title, description, academic_year, semester, status, published_at, duration_seconds)
VALUES ('older00002', 'ON_AIR', 'ქუჩის მუსიკოსები რუსთაველზე', 'სატესტო აღწერა.', 2026, 'FALL', 'PUBLISHED', '2026-11-03T12:00:00+04:00', 495)
ON CONFLICT (public_id) DO NOTHING;
INSERT INTO material_author (material_id, author_id, role, position)
SELECT m.id, a.id, 'ჟურნალისტი', 1 FROM material m, author a WHERE m.public_id = 'older00002' AND a.first_name = 'ბექა' AND a.last_name = 'ტყეშელაშვილი'
ON CONFLICT DO NOTHING;

INSERT INTO material (public_id, section_code, title, description, academic_year, semester, status, published_at, duration_seconds)
VALUES ('older00003', 'ON_AIR', 'პოდკასტი „პირველი კურსი“: სესიის კვირა', 'სატესტო აღწერა.', 2026, 'FALL', 'PUBLISHED', '2026-10-28T12:00:00+04:00', 1622)
ON CONFLICT (public_id) DO NOTHING;
INSERT INTO material_author (material_id, author_id, role, position)
SELECT m.id, a.id, 'ჟურნალისტი', 1 FROM material m, author a WHERE m.public_id = 'older00003' AND a.first_name = 'ანა' AND a.last_name = 'ხუციშვილი'
ON CONFLICT DO NOTHING;

INSERT INTO material (public_id, section_code, title, description, academic_year, semester, status, published_at, duration_seconds)
VALUES ('older00004', 'ON_AIR', 'ხმები ბაზრიდან', 'სატესტო აღწერა.', 2026, 'FALL', 'PUBLISHED', '2026-10-21T12:00:00+04:00', 590)
ON CONFLICT (public_id) DO NOTHING;
INSERT INTO material_author (material_id, author_id, role, position)
SELECT m.id, a.id, 'ჟურნალისტი', 1 FROM material m, author a WHERE m.public_id = 'older00004' AND a.first_name = 'მარიამ' AND a.last_name = 'ლომიძე'
ON CONFLICT DO NOTHING;

INSERT INTO material (public_id, section_code, title, description, academic_year, semester, status, published_at, duration_seconds)
VALUES ('older00005', 'ON_AIR', 'როგორ მზადდება სტუდენტური გაზეთი', 'სატესტო აღწერა.', 2026, 'FALL', 'PUBLISHED', '2026-10-14T12:00:00+04:00', 753)
ON CONFLICT (public_id) DO NOTHING;
INSERT INTO material_author (material_id, author_id, role, position)
SELECT m.id, a.id, 'ჟურნალისტი', 1 FROM material m, author a WHERE m.public_id = 'older00005' AND a.first_name = 'თამარ' AND a.last_name = 'ქავთარაძე'
ON CONFLICT DO NOTHING;

INSERT INTO material (public_id, section_code, title, description, academic_year, semester, status, published_at, duration_seconds)
VALUES ('older00006', 'ON_AIR', 'ინტერვიუ: პირველი რეპორტაჟი', 'სატესტო აღწერა.', 2026, 'FALL', 'PUBLISHED', '2026-10-07T12:00:00+04:00', 1090)
ON CONFLICT (public_id) DO NOTHING;
INSERT INTO material_author (material_id, author_id, role, position)
SELECT m.id, a.id, 'ჟურნალისტი', 1 FROM material m, author a WHERE m.public_id = 'older00006' AND a.first_name = 'ლუკა' AND a.last_name = 'მამალაძე'
ON CONFLICT DO NOTHING;

UPDATE material SET description = 'რადიოსიუჟეტი გამყიდველებზე, რომლებიც ბაზრობას შუაღამისას ხსნიან, და ქალაქზე, რომელიც მხოლოდ ღამით ჩანს ასე.' WHERE public_id = 'night00001';

INSERT INTO material (public_id, section_code, title, description, academic_year, semester, status, published_at, duration_seconds)
VALUES ('older00007', 'ON_AIR', 'რადიოსიუჟეტი: შემოდგომის ფესტივალი', 'სატესტო აღწერა.', 2026, 'FALL', 'PUBLISHED', '2026-09-30T12:00:00+04:00', 345)
ON CONFLICT (public_id) DO NOTHING;
INSERT INTO material_author (material_id, author_id, role, position)
SELECT m.id, a.id, 'ჟურნალისტი', 1 FROM material m, author a WHERE m.public_id = 'older00007' AND a.first_name = 'სალომე' AND a.last_name = 'წიკლაური'
ON CONFLICT DO NOTHING;

INSERT INTO material (public_id, section_code, title, description, academic_year, semester, status, published_at, duration_seconds)
VALUES ('older00008', 'ON_AIR', 'საგაზაფხულო ღია კარის დღე', 'სატესტო აღწერა.', 2025, 'SPRING', 'PUBLISHED', '2026-05-15T12:00:00+04:00', 512)
ON CONFLICT (public_id) DO NOTHING;
INSERT INTO material_author (material_id, author_id, role, position)
SELECT m.id, a.id, 'ჟურნალისტი', 1 FROM material m, author a WHERE m.public_id = 'older00008' AND a.first_name = 'ლუკა' AND a.last_name = 'მამალაძე'
ON CONFLICT DO NOTHING;

INSERT INTO material (public_id, section_code, title, description, academic_year, semester, status, published_at, duration_seconds)
VALUES ('older00009', 'ON_AIR', 'ზამთრის სესია: რჩევები', 'სატესტო აღწერა.', 2025, 'FALL', 'PUBLISHED', '2025-12-10T12:00:00+04:00', 431)
ON CONFLICT (public_id) DO NOTHING;
INSERT INTO material_author (material_id, author_id, role, position)
SELECT m.id, a.id, 'ჟურნალისტი', 1 FROM material m, author a WHERE m.public_id = 'older00009' AND a.first_name = 'ანა' AND a.last_name = 'ხუციშვილი'
ON CONFLICT DO NOTHING;

INSERT INTO material (public_id, section_code, title, description, academic_year, semester, status, published_at, photo_count)
VALUES ('windows001', 'FRAME', 'ძველი უბნის ფანჯრები', 'სატესტო აღწერა.', 2026, 'FALL', 'PUBLISHED', '2026-10-02T12:00:00+04:00', 20)
ON CONFLICT (public_id) DO NOTHING;
INSERT INTO material_author (material_id, author_id, role, position)
SELECT m.id, a.id, 'ავტორი', 1 FROM material m, author a WHERE m.public_id = 'windows001' AND a.first_name = 'ნინო' AND a.last_name = 'ბერიძე'
ON CONFLICT DO NOTHING;

INSERT INTO material (public_id, section_code, title, description, academic_year, semester, status, published_at, photo_count)
VALUES ('kvali00002', 'PRINT_MEDIA', 'ჟურნალი „კვალი“, №2', 'სატესტო აღწერა.', 2025, 'SPRING', 'PUBLISHED', '2026-05-15T12:00:00+04:00', NULL)
ON CONFLICT (public_id) DO NOTHING;
INSERT INTO material_author (material_id, author_id, role, position)
SELECT m.id, a.id, 'ავტორი', 1 FROM material m, author a WHERE m.public_id = 'kvali00002' AND a.first_name = 'ნინო' AND a.last_name = 'ბერიძე'
ON CONFLICT DO NOTHING;

-- სატესტო ბმული: SoundCloud-ის დოკუმენტაციის საჯარო მაგალითი. ადრინდელ გამოგონილ მისამართებსაც ცვლის.
UPDATE material SET audio_url = 'https://soundcloud.com/forss/flickermood' WHERE section_code = 'ON_AIR' AND (audio_url IS NULL AND status = 'PUBLISHED' OR audio_url LIKE 'https://example.com/%');
UPDATE material SET transcript = 'ჟურნალისტი: საათი თორმეტს უჩვენებს. ქუჩა, რომელიც დღისით ცარიელია, ახლა ფარნებით არის განათებული.
გამყიდველი: დღისით სხვა სამსახური მაქვს. აქ ათი წელია ვდგავარ, ხალხი უკვე მიცნობს.
ჟურნალისტი: რას ყიდულობენ ყველაზე ხშირად ამ დროს?
გამყიდველი: ცხელ პურს და ჩაის. ზამთარში ყველა თბილს ეძებს.
ჟურნალისტი: ბაზრობა დილის ხუთ საათზე იხურება, როცა ქალაქი ნელ-ნელა იღვიძებს.' WHERE public_id = 'night00001';
INSERT INTO author (first_name, last_name) SELECT 'ქეთევან', 'სულაბერიძე' WHERE NOT EXISTS (SELECT 1 FROM author WHERE last_name = 'სულაბერიძე');
INSERT INTO material_author (material_id, author_id, role, position)
SELECT m.id, a.id, 'ხელმძღვანელი ლექტორი', 3 FROM material m, author a WHERE m.public_id = 'night00001' AND a.last_name = 'სულაბერიძე'
ON CONFLICT DO NOTHING;

UPDATE material_author SET supervisor = TRUE WHERE role = 'ხელმძღვანელი ლექტორი' AND material_id = (SELECT id FROM material WHERE public_id = 'night00001');

-- სატესტო ვიდეო: Big Buck Bunny (Blender Foundation, ღია ლიცენზია).
UPDATE material SET video_url = 'https://www.youtube.com/watch?v=aqz-KE-bpKQ' WHERE section_code = 'TV' AND video_url IS NULL AND status = 'PUBLISHED';
-- სატესტო ფოტოები: ექვსი ილუსტრაცია მეორდება photo_count-ის რაოდენობით.
INSERT INTO material_photo (material_id, position, url)
SELECT m.id, n, '/demo/photo-' || (1 + (n - 1) % 6) || '.jpg'
FROM material m CROSS JOIN LATERAL generate_series(1, m.photo_count) AS n
WHERE m.section_code = 'FRAME' AND m.status = 'PUBLISHED'
ON CONFLICT DO NOTHING;
-- სატესტო ჟურნალი: ყველა ნომერს ერთი და იგივე გამოგონილი PDF აქვს.
UPDATE material SET pdf_url = '/demo/magazine.pdf' WHERE section_code = 'PRINT_MEDIA' AND pdf_url IS NULL AND status = 'PUBLISHED';

-- გამოგონილი სატესტო სიახლეები (14, რომ „მეტის ჩვენება“ გამოჩნდეს).
INSERT INTO news (public_id, title, body, image_url, academic_year, semester, status, published_at)
VALUES ('info000001', 'გაცვლითი პროგრამის საინფორმაციო შეხვედრა', E'ეს გამოგონილი სატესტო სიახლეა.\n\nმეორე აბზაცი მხოლოდ გვერდის შესამოწმებლად წერია.', '/demo/photo-1.jpg', 2026, 'FALL', 'PUBLISHED', '2026-12-20T08:00:00.000Z')
ON CONFLICT (public_id) DO NOTHING;
INSERT INTO news_author (news_id, author_id, role, position)
SELECT n.id, a.id, 'ჟურნალისტი', 1 FROM news n, author a WHERE n.public_id = 'info000001' AND a.first_name = 'ანა' AND a.last_name = 'ხუციშვილი'
ON CONFLICT DO NOTHING;
INSERT INTO news (public_id, title, body, image_url, academic_year, semester, status, published_at)
VALUES ('info000002', 'მედიალაბში ახალი სტუდია გაიხსნა', E'ეს გამოგონილი სატესტო სიახლეა.\n\nმეორე აბზაცი მხოლოდ გვერდის შესამოწმებლად წერია.', '/demo/photo-2.jpg', 2026, 'FALL', 'PUBLISHED', '2026-12-16T08:00:00.000Z')
ON CONFLICT (public_id) DO NOTHING;
INSERT INTO news_author (news_id, author_id, role, position)
SELECT n.id, a.id, 'ჟურნალისტი', 1 FROM news n, author a WHERE n.public_id = 'info000002' AND a.first_name = 'ანა' AND a.last_name = 'ხუციშვილი'
ON CONFLICT DO NOTHING;
INSERT INTO news (public_id, title, body, image_url, academic_year, semester, status, published_at)
VALUES ('info000003', 'სტუდენტური ფოტოგამოფენა', E'ეს გამოგონილი სატესტო სიახლეა.\n\nმეორე აბზაცი მხოლოდ გვერდის შესამოწმებლად წერია.', '/demo/photo-3.jpg', 2026, 'FALL', 'PUBLISHED', '2026-12-12T08:00:00.000Z')
ON CONFLICT (public_id) DO NOTHING;
INSERT INTO news_author (news_id, author_id, role, position)
SELECT n.id, a.id, 'ჟურნალისტი', 1 FROM news n, author a WHERE n.public_id = 'info000003' AND a.first_name = 'ანა' AND a.last_name = 'ხუციშვილი'
ON CONFLICT DO NOTHING;
INSERT INTO news (public_id, title, body, image_url, academic_year, semester, status, published_at)
VALUES ('info000004', 'ღია ლექცია რადიოჟურნალისტიკაზე', E'ეს გამოგონილი სატესტო სიახლეა.\n\nმეორე აბზაცი მხოლოდ გვერდის შესამოწმებლად წერია.', '/demo/photo-4.jpg', 2026, 'FALL', 'PUBLISHED', '2026-12-08T08:00:00.000Z')
ON CONFLICT (public_id) DO NOTHING;
INSERT INTO news_author (news_id, author_id, role, position)
SELECT n.id, a.id, 'ჟურნალისტი', 1 FROM news n, author a WHERE n.public_id = 'info000004' AND a.first_name = 'ანა' AND a.last_name = 'ხუციშვილი'
ON CONFLICT DO NOTHING;
INSERT INTO news (public_id, title, body, image_url, academic_year, semester, status, published_at)
VALUES ('info000005', 'ჟურნალის ახალი ნომრის პრეზენტაცია', E'ეს გამოგონილი სატესტო სიახლეა.\n\nმეორე აბზაცი მხოლოდ გვერდის შესამოწმებლად წერია.', '/demo/photo-5.jpg', 2026, 'FALL', 'PUBLISHED', '2026-12-04T08:00:00.000Z')
ON CONFLICT (public_id) DO NOTHING;
INSERT INTO news_author (news_id, author_id, role, position)
SELECT n.id, a.id, 'ჟურნალისტი', 1 FROM news n, author a WHERE n.public_id = 'info000005' AND a.first_name = 'ანა' AND a.last_name = 'ხუციშვილი'
ON CONFLICT DO NOTHING;
INSERT INTO news (public_id, title, body, image_url, academic_year, semester, status, published_at)
VALUES ('info000006', 'ვიდეოგადაღების ვორქშოპი', E'ეს გამოგონილი სატესტო სიახლეა.\n\nმეორე აბზაცი მხოლოდ გვერდის შესამოწმებლად წერია.', '/demo/photo-6.jpg', 2026, 'FALL', 'PUBLISHED', '2026-11-30T08:00:00.000Z')
ON CONFLICT (public_id) DO NOTHING;
INSERT INTO news_author (news_id, author_id, role, position)
SELECT n.id, a.id, 'ჟურნალისტი', 1 FROM news n, author a WHERE n.public_id = 'info000006' AND a.first_name = 'ანა' AND a.last_name = 'ხუციშვილი'
ON CONFLICT DO NOTHING;
INSERT INTO news (public_id, title, body, image_url, academic_year, semester, status, published_at)
VALUES ('info000007', 'სტუდენტური კონფერენცია', E'ეს გამოგონილი სატესტო სიახლეა.\n\nმეორე აბზაცი მხოლოდ გვერდის შესამოწმებლად წერია.', '/demo/photo-1.jpg', 2026, 'FALL', 'PUBLISHED', '2026-11-26T08:00:00.000Z')
ON CONFLICT (public_id) DO NOTHING;
INSERT INTO news_author (news_id, author_id, role, position)
SELECT n.id, a.id, 'ჟურნალისტი', 1 FROM news n, author a WHERE n.public_id = 'info000007' AND a.first_name = 'ანა' AND a.last_name = 'ხუციშვილი'
ON CONFLICT DO NOTHING;
INSERT INTO news (public_id, title, body, image_url, academic_year, semester, status, published_at)
VALUES ('info000008', 'სპორტული ტურნირი კამპუსში', E'ეს გამოგონილი სატესტო სიახლეა.\n\nმეორე აბზაცი მხოლოდ გვერდის შესამოწმებლად წერია.', '/demo/photo-2.jpg', 2026, 'FALL', 'PUBLISHED', '2026-11-22T08:00:00.000Z')
ON CONFLICT (public_id) DO NOTHING;
INSERT INTO news_author (news_id, author_id, role, position)
SELECT n.id, a.id, 'ჟურნალისტი', 1 FROM news n, author a WHERE n.public_id = 'info000008' AND a.first_name = 'ანა' AND a.last_name = 'ხუციშვილი'
ON CONFLICT DO NOTHING;
INSERT INTO news (public_id, title, body, image_url, academic_year, semester, status, published_at)
VALUES ('info000009', 'ბიბლიოთეკის განახლებული საათები', E'ეს გამოგონილი სატესტო სიახლეა.\n\nმეორე აბზაცი მხოლოდ გვერდის შესამოწმებლად წერია.', '/demo/photo-3.jpg', 2026, 'FALL', 'PUBLISHED', '2026-11-18T08:00:00.000Z')
ON CONFLICT (public_id) DO NOTHING;
INSERT INTO news_author (news_id, author_id, role, position)
SELECT n.id, a.id, 'ჟურნალისტი', 1 FROM news n, author a WHERE n.public_id = 'info000009' AND a.first_name = 'ანა' AND a.last_name = 'ხუციშვილი'
ON CONFLICT DO NOTHING;
INSERT INTO news (public_id, title, body, image_url, academic_year, semester, status, published_at)
VALUES ('info000010', 'საგაზაფხულო რეგისტრაცია', E'ეს გამოგონილი სატესტო სიახლეა.\n\nმეორე აბზაცი მხოლოდ გვერდის შესამოწმებლად წერია.', '/demo/photo-4.jpg', 2026, 'FALL', 'PUBLISHED', '2026-11-14T08:00:00.000Z')
ON CONFLICT (public_id) DO NOTHING;
INSERT INTO news_author (news_id, author_id, role, position)
SELECT n.id, a.id, 'ჟურნალისტი', 1 FROM news n, author a WHERE n.public_id = 'info000010' AND a.first_name = 'ანა' AND a.last_name = 'ხუციშვილი'
ON CONFLICT DO NOTHING;
INSERT INTO news (public_id, title, body, image_url, academic_year, semester, status, published_at)
VALUES ('info000011', 'მოხალისეთა შეხვედრა', E'ეს გამოგონილი სატესტო სიახლეა.\n\nმეორე აბზაცი მხოლოდ გვერდის შესამოწმებლად წერია.', '/demo/photo-5.jpg', 2026, 'FALL', 'PUBLISHED', '2026-11-10T08:00:00.000Z')
ON CONFLICT (public_id) DO NOTHING;
INSERT INTO news_author (news_id, author_id, role, position)
SELECT n.id, a.id, 'ჟურნალისტი', 1 FROM news n, author a WHERE n.public_id = 'info000011' AND a.first_name = 'ანა' AND a.last_name = 'ხუციშვილი'
ON CONFLICT DO NOTHING;
INSERT INTO news (public_id, title, body, image_url, academic_year, semester, status, published_at)
VALUES ('info000012', 'კინოჩვენების საღამო', E'ეს გამოგონილი სატესტო სიახლეა.\n\nმეორე აბზაცი მხოლოდ გვერდის შესამოწმებლად წერია.', '/demo/photo-6.jpg', 2026, 'FALL', 'PUBLISHED', '2026-11-06T08:00:00.000Z')
ON CONFLICT (public_id) DO NOTHING;
INSERT INTO news_author (news_id, author_id, role, position)
SELECT n.id, a.id, 'ჟურნალისტი', 1 FROM news n, author a WHERE n.public_id = 'info000012' AND a.first_name = 'ანა' AND a.last_name = 'ხუციშვილი'
ON CONFLICT DO NOTHING;
INSERT INTO news (public_id, title, body, image_url, academic_year, semester, status, published_at)
VALUES ('info000013', 'პოდკასტის კონკურსი', E'ეს გამოგონილი სატესტო სიახლეა.\n\nმეორე აბზაცი მხოლოდ გვერდის შესამოწმებლად წერია.', '/demo/photo-1.jpg', 2026, 'FALL', 'PUBLISHED', '2026-11-02T08:00:00.000Z')
ON CONFLICT (public_id) DO NOTHING;
INSERT INTO news_author (news_id, author_id, role, position)
SELECT n.id, a.id, 'ჟურნალისტი', 1 FROM news n, author a WHERE n.public_id = 'info000013' AND a.first_name = 'ანა' AND a.last_name = 'ხუციშვილი'
ON CONFLICT DO NOTHING;
INSERT INTO news (public_id, title, body, image_url, academic_year, semester, status, published_at)
VALUES ('info000014', 'ზამთრის სკოლა', E'ეს გამოგონილი სატესტო სიახლეა.\n\nმეორე აბზაცი მხოლოდ გვერდის შესამოწმებლად წერია.', '/demo/photo-2.jpg', 2026, 'FALL', 'PUBLISHED', '2026-10-29T08:00:00.000Z')
ON CONFLICT (public_id) DO NOTHING;
INSERT INTO news_author (news_id, author_id, role, position)
SELECT n.id, a.id, 'ჟურნალისტი', 1 FROM news n, author a WHERE n.public_id = 'info000014' AND a.first_name = 'ანა' AND a.last_name = 'ხუციშვილი'
ON CONFLICT DO NOTHING;
-- საინფორმაციო გვერდების სატესტო ტექსტი; ნამდვილს მედიალაბი მოგვაწვდის.
INSERT INTO info_page (code, locale, title, body) VALUES
('about', 'ge', 'ჩვენ შესახებ', E'სატესტო ტექსტი.\n\nმედიალაბი სტუდენტების სასწავლო სივრცეა, სადაც იქმნება ჟურნალები, რადიოსიუჟეტები, ტელესიუჟეტები და ფოტორეპორტაჟები.'),
('about', 'en', 'About us', E'Placeholder text.\n\nThe media lab is a learning space where students make magazines, radio stories, TV stories and photo reports.'),
('contact', 'ge', 'კონტაქტი', E'სატესტო ტექსტი.\n\nელფოსტა: medialab@example.com\nმისამართი: დაზუსტდება'),
('contact', 'en', 'Contact', E'Placeholder text.\n\nEmail: medialab@example.com\nAddress: to be confirmed')
ON CONFLICT (code, locale) DO NOTHING;
-- ორი ძველი სიახლე ფილტრის შესამოწმებლად.
INSERT INTO news (public_id, title, body, academic_year, semester, status, published_at) VALUES
('info000015', 'საგაზაფხულო გამოფენის შედეგები', 'სატესტო სიახლე.', 2025, 'SPRING', 'PUBLISHED', '2026-04-15T12:00:00+04:00'),
('info000016', 'მედიალაბის ღია კარის დღე', 'სატესტო სიახლე.', 2025, 'SPRING', 'PUBLISHED', '2026-03-10T12:00:00+04:00')
ON CONFLICT (public_id) DO NOTHING;
INSERT INTO news_author (news_id, author_id, role, position)
SELECT n.id, a.id, 'ჟურნალისტი', 1 FROM news n, author a WHERE n.public_id IN ('info000015', 'info000016') AND a.first_name = 'ანა' AND a.last_name = 'ხუციშვილი'
ON CONFLICT DO NOTHING;

-- გამოგონილი სატესტო სტატიები SEU Stories-ისთვის.
INSERT INTO material (public_id, section_code, title, description, body, academic_year, semester, status, published_at, cover_url)
VALUES ('story00001', 'STORIES', 'პირველი კვირა რედაქციაში', 'როგორ იწყება სტუდენტური რეპორტაჟი: იდეიდან პირველ აბზაცამდე.', E'ეს გამოგონილი სატესტო სტატიაა.\n\nმეორე აბზაცი აჩვენებს, როგორ იკითხება გრძელი ტექსტი: სტრიქონის სიგრძე, დაშორება და აბზაცებს შორის ინტერვალი.\n\nმესამე აბზაცი მხოლოდ გვერდის შესამოწმებლად წერია.', 2026, 'FALL', 'PUBLISHED', '2026-12-18T12:00:00+04:00', '/demo/photo-2.jpg')
ON CONFLICT (public_id) DO NOTHING;
INSERT INTO material_author (material_id, author_id, role, position)
SELECT m.id, a.id, 'ჟურნალისტი', 1 FROM material m, author a WHERE m.public_id = 'story00001' AND a.first_name = 'ნინო' AND a.last_name = 'ბერიძე'
ON CONFLICT DO NOTHING;
INSERT INTO material (public_id, section_code, title, description, body, academic_year, semester, status, published_at, cover_url)
VALUES ('story00002', 'STORIES', 'ინტერვიუ: ერთი დღე ბიბლიოთეკართან', 'რას კითხულობენ სტუდენტები და რატომ არის ბიბლიოთეკა საღამოს სავსე.', E'ეს გამოგონილი სატესტო სტატიაა.\n\nმეორე აბზაცი აჩვენებს, როგორ იკითხება გრძელი ტექსტი: სტრიქონის სიგრძე, დაშორება და აბზაცებს შორის ინტერვალი.\n\nმესამე აბზაცი მხოლოდ გვერდის შესამოწმებლად წერია.', 2026, 'FALL', 'PUBLISHED', '2026-12-11T12:00:00+04:00', '/demo/photo-4.jpg')
ON CONFLICT (public_id) DO NOTHING;
INSERT INTO material_author (material_id, author_id, role, position)
SELECT m.id, a.id, 'ავტორი', 1 FROM material m, author a WHERE m.public_id = 'story00002' AND a.first_name = 'თამარ' AND a.last_name = 'ქავთარაძე'
ON CONFLICT DO NOTHING;
INSERT INTO material (public_id, section_code, title, description, body, academic_year, semester, status, published_at, cover_url)
VALUES ('story00003', 'STORIES', 'ანალიტიკა: როგორ დადიან სტუდენტები უნივერსიტეტში', 'ავტობუსი, მეტრო თუ ფეხით: რას ირჩევენ კურსელები და რატომ.', E'ეს გამოგონილი სატესტო სტატიაა.\n\nმეორე აბზაცი აჩვენებს, როგორ იკითხება გრძელი ტექსტი: სტრიქონის სიგრძე, დაშორება და აბზაცებს შორის ინტერვალი.\n\nმესამე აბზაცი მხოლოდ გვერდის შესამოწმებლად წერია.', 2026, 'FALL', 'PUBLISHED', '2026-11-30T12:00:00+04:00', '/demo/photo-6.jpg')
ON CONFLICT (public_id) DO NOTHING;
INSERT INTO material_author (material_id, author_id, role, position)
SELECT m.id, a.id, 'ავტორი', 1 FROM material m, author a WHERE m.public_id = 'story00003' AND a.first_name = 'ლუკა' AND a.last_name = 'მამალაძე'
ON CONFLICT DO NOTHING;
