DELETE FROM bookmarks;
ALTER TABLE bookmarks ALTER COLUMN id RESTART WITH 1;
INSERT INTO bookmarks(id, title, url, created_at) VALUES
(1, 'SivaLabs Blog', 'https://sivalabs.in', '2026-01-10 00:00:00'),
(2, 'JetBrains Blog', 'https://blog.jetbrains.com', '2026-01-14 00:00:00'),
(3, 'Spring Blog', 'https://spring.io/blog', '2026-01-20 00:00:00');
ALTER TABLE bookmarks ALTER COLUMN id RESTART WITH 4;
