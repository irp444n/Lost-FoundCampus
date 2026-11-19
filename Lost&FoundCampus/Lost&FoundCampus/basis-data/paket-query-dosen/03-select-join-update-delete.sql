USE campus_sql_demo;
-- A. SELECT dan WHERE: hasil satu baris Kunci loker contoh.
SELECT id,kind,title,status FROM report WHERE kind='LOST' AND status='OPEN';

-- B. JOIN: tampilkan nama pelapor, kategori, dan lokasi tanpa menyalinnya ke report.
SELECT r.id,r.title,r.kind,p.nama AS pelapor,k.name AS kategori,l.name AS lokasi,r.status
FROM report r JOIN pengguna p ON p.id_pengguna=r.owner_id
JOIN master_option k ON k.id=r.category_id
JOIN master_option l ON l.id=r.location_id
ORDER BY r.id;

-- C. JOIN satu tabel dengan dua alias: satu klaim menunjuk dua laporan.
SELECT c.id AS klaim,h.title AS barang_hilang,t.title AS barang_temuan,
 p.nama AS pemilik,n.nama AS penemu,c.status
FROM claim c JOIN report h ON h.id=c.lost_id JOIN report t ON t.id=c.found_id
JOIN pengguna p ON p.id_pengguna=h.owner_id JOIN pengguna n ON n.id_pengguna=t.owner_id;

-- D. Agregasi, LEFT JOIN, GROUP BY: pengguna tanpa rating tetap terlihat.
SELECT u.nama,COUNT(p.id) AS jumlah_rating,ROUND(AVG(p.skor),2) AS rata_rata
FROM pengguna u LEFT JOIN penilaian_pengguna p ON p.penerima_id=u.id_pengguna
GROUP BY u.id_pengguna,u.nama ORDER BY u.id_pengguna;
-- Pemilik 4.00, Penemu 5.00, Petugas NULL (belum dinilai, bukan bernilai nol).

-- E. JOIN pesan dengan pengirimnya.
SELECT p.id,u.nama AS pengirim,p.isi,p.dikirim
FROM pesan_diskusi p JOIN pengguna u ON u.id_pengguna=p.pengirim_id ORDER BY p.id;

-- F. Subquery: pengguna yang sudah menerima minimal satu penilaian.
SELECT nama FROM pengguna u
WHERE EXISTS (SELECT 1 FROM penilaian_pengguna p WHERE p.penerima_id=u.id_pengguna);

-- G. UPDATE dan ROLLBACK. Jalankan sebagai satu blok di koneksi yang sama.
SET @contoh=(SELECT id FROM report WHERE title='Kunci loker contoh');
START TRANSACTION;
SELECT color AS sebelum FROM report WHERE id=@contoh;
UPDATE report SET color='Biru tua',version=version+1 WHERE id=@contoh;
SELECT color AS selama_transaksi FROM report WHERE id=@contoh;
ROLLBACK;
SELECT color AS sesudah_rollback FROM report WHERE id=@contoh;
-- Biru -> Biru tua -> Biru. Perubahan tidak dipermanenkan.

-- H. INSERT, DELETE, SAVEPOINT, dan COMMIT pada baris baru yang tidak direferensikan.
START TRANSACTION;
INSERT INTO master_option(kind,name,active) VALUES ('CATEGORY','Kategori sementara demo SQL',TRUE);
SET @sementara=LAST_INSERT_ID();
SAVEPOINT sebelum_hapus;
DELETE FROM master_option WHERE id=@sementara;
SELECT COUNT(*) AS setelah_delete FROM master_option WHERE id=@sementara;
ROLLBACK TO SAVEPOINT sebelum_hapus;
SELECT COUNT(*) AS setelah_pulih FROM master_option WHERE id=@sementara;
DELETE FROM master_option WHERE id=@sementara;
COMMIT;
SELECT COUNT(*) AS hasil_akhir FROM master_option WHERE id=@sementara;
-- Hasil berurutan: 0, 1, 0. Tidak meninggalkan kategori sementara.

-- I. Struktur dan indeks. EXPLAIN menunjukkan rencana, bukan hasil SELECT.
SHOW CREATE TABLE report;
SHOW CREATE TABLE penilaian_pengguna;
SHOW INDEX FROM report;
EXPLAIN SELECT id,title FROM report WHERE status='OPEN' AND kind='LOST';
-- Pada data sedikit, optimizer boleh memilih scan tabel. Jangan mengklaim indeks
-- pasti dipakai atau pasti lebih cepat hanya dari contoh kecil ini.

-- J. CREATE/ALTER/DROP: demonstrasi pada tabel sementara milik sesi ini.
-- Ini bukan tabel web dan tidak meninggalkan objek permanen.
CREATE TEMPORARY TABLE latihan_ddl (id INT PRIMARY KEY, nama VARCHAR(50) NOT NULL);
ALTER TABLE latihan_ddl ADD COLUMN catatan VARCHAR(100) NOT NULL DEFAULT '';
INSERT INTO latihan_ddl(id,nama,catatan) VALUES (1,'Contoh perubahan struktur','Kolom ditambahkan dengan ALTER TABLE');
SELECT * FROM latihan_ddl;
DROP TEMPORARY TABLE latihan_ddl;
