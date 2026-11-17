USE campus_rps_lab;

-- Data sintetis khusus lab. Jalankan seluruh berkas dalam satu tab/koneksi.
START TRANSACTION;
INSERT INTO pengguna(nama,email,password_hash,no_whatsapp,role,status_akun)
SELECT 'Mahasiswa Praktikum','rps@campus.invalid','DATA_LATIHAN','', 'pelapor','nonaktif'
WHERE NOT EXISTS (SELECT 1 FROM pengguna WHERE email='rps@campus.invalid');
SET @pelapor = (SELECT id_pengguna FROM pengguna WHERE email='rps@campus.invalid');
INSERT INTO pelapor(id_pengguna,tipe_pelapor,nomor_induk,unit_asal)
SELECT @pelapor,'mahasiswa','LAB-RPS-01','Informatika'
WHERE NOT EXISTS (SELECT 1 FROM pelapor WHERE id_pengguna=@pelapor);

SET @kategori = (SELECT id FROM master_option WHERE kind='CATEGORY' AND name='Kunci');
SET @lokasi = (SELECT id FROM master_option WHERE kind='LOCATION' AND name='Perpustakaan');
INSERT INTO report(owner_id,kind,title,description,category_id,location_id,
                   location_detail,color,brand,secret_detail,storage_note,occurred_at,created_at,status)
SELECT @pelapor,'LOST','Kunci loker contoh','Gantungan kain',@kategori,@lokasi,
       'Lantai dasar','Biru','','','','2026-01-12 09:15:00','2026-01-12 10:00:00','OPEN'
WHERE NOT EXISTS (
    SELECT 1 FROM report WHERE owner_id=@pelapor AND title='Kunci loker contoh'
);
COMMIT;

-- Query ini sama dengan aljabar dan kalkulus relasional di README.
SELECT r.id, r.title
FROM report AS r
JOIN master_option AS l ON l.id=r.location_id
WHERE r.kind='LOST' AND r.status='OPEN' AND l.kind='LOCATION' AND l.name='Perpustakaan';

SELECT * FROM v_laporan_terbuka ORDER BY id;
CALL cari_laporan_lokasi('LOST','Perpustakaan');
SELECT hari_sejak_kejadian('2026-01-12','2026-01-15') AS selisih_hari;

SHOW INDEX FROM report;
EXPLAIN SELECT id, title FROM report
WHERE status='OPEN' AND kind='LOST' AND category_id=@kategori AND location_id=@lokasi
ORDER BY occurred_at;

-- TCL dan trigger. Ubah hanya laporan contoh lalu batalkan transaksi.
SET @laporan = (SELECT id FROM report WHERE owner_id=@pelapor AND title='Kunci loker contoh');
START TRANSACTION;
UPDATE report SET status='CANCELLED' WHERE id=@laporan AND status='OPEN';
SELECT r.title,a.status_lama,a.status_baru FROM audit_status_lab AS a
JOIN report AS r ON r.id=a.report_id WHERE r.id=@laporan;
ROLLBACK;
SELECT status AS sesudah_rollback FROM report WHERE id=@laporan;
SELECT COUNT(*) AS jejak_yang_tersisa FROM audit_status_lab WHERE report_id=@laporan;

-- DELETE terarah pada data contoh dan pemulihan lewat savepoint.
START TRANSACTION;
SAVEPOINT sebelum_hapus;
DELETE FROM report WHERE id=@laporan;
SELECT COUNT(*) AS saat_dihapus FROM report WHERE id=@laporan;
ROLLBACK TO SAVEPOINT sebelum_hapus;
COMMIT;
SELECT COUNT(*) AS sesudah_dipulihkan FROM report WHERE id=@laporan;
