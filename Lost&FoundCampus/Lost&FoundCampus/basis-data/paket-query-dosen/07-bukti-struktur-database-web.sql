-- Hanya membaca metadata database web yang sudah digunakan.
USE campusfound;
SELECT DATABASE() AS database_aktif;
SHOW TABLES;
SHOW CREATE TABLE pengguna;
SHOW CREATE TABLE pelapor;
SHOW CREATE TABLE report;
SHOW CREATE TABLE claim;
SHOW CREATE TABLE ruang_diskusi;
SHOW CREATE TABLE pesan_diskusi;
SHOW CREATE TABLE penilaian_pengguna;
SELECT version,description,script,success FROM flyway_schema_history ORDER BY installed_rank;
-- history memperlihatkan migrasi yang pernah dijalankan; SHOW CREATE TABLE
-- memperlihatkan definisi tabel saat ini, bukan salinan persis file sumber.
