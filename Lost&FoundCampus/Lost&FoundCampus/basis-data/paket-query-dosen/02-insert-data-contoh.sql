USE campus_sql_demo;
-- Jalankan sekali, berurutan dalam satu tab/koneksi setelah 01.
-- Semua identitas sintetis. password_hash di bawah hanya penanda latihan,
-- bukan hash BCrypt. Akun nonaktif ini tidak dipakai login aplikasi.
START TRANSACTION;
INSERT INTO pengguna(nama,email,password_hash,no_whatsapp,role,status_akun)
VALUES ('Pemilik Contoh','pemilik@campus.invalid','BUKAN_AKUN_LOGIN','','pelapor','nonaktif');
SET @pemilik = LAST_INSERT_ID();
INSERT INTO pengguna(nama,email,password_hash,no_whatsapp,role,status_akun)
VALUES ('Penemu Contoh','penemu@campus.invalid','BUKAN_AKUN_LOGIN','','pelapor','nonaktif');
SET @penemu = LAST_INSERT_ID();
INSERT INTO pengguna(nama,email,password_hash,no_whatsapp,role,status_akun)
VALUES ('Petugas Contoh','petugas@campus.invalid','BUKAN_AKUN_LOGIN','','admin','nonaktif');
SET @petugas = LAST_INSERT_ID();

INSERT INTO pelapor(id_pengguna,tipe_pelapor,nomor_induk,unit_asal) VALUES
(@pemilik,'mahasiswa','DEMO-SQL-001','Informatika'),
(@penemu,'mahasiswa','DEMO-SQL-002','Informatika');

-- ID diambil dari data master, bukan ditebak atau selalu dianggap 1.
SET @kategori = (SELECT id FROM master_option WHERE kind='CATEGORY' AND name='Lainnya');
SET @kunci = (SELECT id FROM master_option WHERE kind='CATEGORY' AND name='Kunci');
SET @lokasi = (SELECT id FROM master_option WHERE kind='LOCATION' AND name='Perpustakaan');

INSERT INTO report(owner_id,kind,title,description,category_id,location_id,
 location_detail,color,brand,secret_detail,storage_note,occurred_at,created_at,status)
VALUES (@pemilik,'LOST','Tumbler biru contoh','Tumbler biru dengan pegangan hitam.',
 @kategori,@lokasi,'Meja lantai satu','Biru','Contoh','','',
 '2026-11-17 09:00:00','2026-11-17 10:00:00','OPEN');
SET @hilang = LAST_INSERT_ID();
INSERT INTO report(owner_id,kind,title,description,category_id,location_id,
 location_detail,color,brand,secret_detail,storage_note,occurred_at,created_at,status)
VALUES (@penemu,'FOUND','Tumbler biru contoh','Tumbler biru dengan pegangan hitam.',
 @kategori,@lokasi,'Meja lantai satu','Biru','Contoh','Stiker bunga di bawah tutup',
 'Pos petugas','2026-11-17 09:30:00','2026-11-17 10:10:00','OPEN');
SET @temuan = LAST_INSERT_ID();

-- Satu laporan tambahan tetap OPEN untuk latihan pencarian/view/procedure.
INSERT INTO report(owner_id,kind,title,description,category_id,location_id,
 location_detail,color,brand,secret_detail,storage_note,occurred_at,created_at,status)
VALUES (@pemilik,'LOST','Kunci loker contoh','Kunci loker dengan gantungan kain biru.',
 @kunci,@lokasi,'Lantai dasar','Biru','','','','2026-11-16 09:00:00','2026-11-16 10:00:00','OPEN');

INSERT INTO match_suggestion(lost_id,found_id,score,reasons)
VALUES (@hilang,@temuan,6,'Kategori, nama, lokasi, dan waktu sesuai dalam contoh.');
INSERT INTO ruang_diskusi(lost_id,found_id,dibuat)
VALUES (@hilang,@temuan,'2026-11-17 10:10:00');
SET @ruang = LAST_INSERT_ID();
INSERT INTO pesan_diskusi(ruang_id,pengirim_id,request_id,isi,dikirim) VALUES
(@ruang,@pemilik,UUID(),'Apakah ada stiker bunga di bawah tutup?','2026-11-17 10:20:00'),
(@ruang,@penemu,UUID(),'Ada. Silakan ajukan klaim beserta bukti.','2026-11-17 10:21:00');

INSERT INTO claim(lost_id,found_id,evidence,status,note,recipient,created_at)
VALUES (@hilang,@temuan,'Ada stiker bunga di bawah tutup dan goresan pada pegangan.',
 'PENDING','','','2026-11-17 10:30:00');
SET @klaim = LAST_INSERT_ID();
UPDATE report SET status='IN_REVIEW',version=version+1 WHERE id IN (@hilang,@temuan);
DELETE FROM match_suggestion WHERE lost_id IN (@hilang,@temuan) OR found_id IN (@hilang,@temuan);

UPDATE claim SET status='APPROVED',reviewer_id=@petugas,reviewed_at='2026-11-17 11:00:00',
 note='Bukti contoh sesuai.',version=version+1 WHERE id=@klaim AND status='PENDING';
UPDATE claim SET status='COMPLETED',recipient='Pemilik Contoh',completed_at='2026-11-17 12:00:00',
 version=version+1 WHERE id=@klaim AND status='APPROVED';
UPDATE report SET status='COMPLETED',version=version+1 WHERE id IN (@hilang,@temuan);

INSERT INTO penilaian_pengguna(klaim_id,pemberi_id,penerima_id,skor,ulasan,dikirim) VALUES
(@klaim,@pemilik,@penemu,5,'Penemu membantu pengembalian barang.','2026-11-17 12:10:00'),
(@klaim,@penemu,@pemilik,4,'Pemilik memberikan bukti yang jelas.','2026-11-17 12:15:00');
INSERT INTO notification(user_id,message,target,is_read,created_at) VALUES
(@pemilik,'Serah terima contoh selesai.',CONCAT('/klaim/',@klaim),FALSE,'2026-11-17 12:00:00'),
(@penemu,'Serah terima contoh selesai.',CONCAT('/klaim/',@klaim),FALSE,'2026-11-17 12:00:00');
INSERT INTO activity(actor_id,action,target,created_at)
VALUES (@petugas,'Serah terima contoh',CONCAT('/klaim/',@klaim),'2026-11-17 12:00:00');
COMMIT;

SELECT 'pengguna' AS tabel,COUNT(*) AS jumlah FROM pengguna
UNION ALL SELECT 'report',COUNT(*) FROM report
UNION ALL SELECT 'claim',COUNT(*) FROM claim
UNION ALL SELECT 'ruang_diskusi',COUNT(*) FROM ruang_diskusi
UNION ALL SELECT 'pesan_diskusi',COUNT(*) FROM pesan_diskusi
UNION ALL SELECT 'penilaian_pengguna',COUNT(*) FROM penilaian_pengguna;
-- Hasil: 3 pengguna, 3 report, 1 claim, 1 ruang, 2 pesan, 2 rating.
-- Contoh SQL ini memperagakan relasi/transaksi. Foto tidak dimasukkan.
-- Validasi foto, status akun, bukti, dan hak akses tetap tanggung jawab service web.
