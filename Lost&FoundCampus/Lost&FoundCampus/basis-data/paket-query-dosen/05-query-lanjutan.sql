USE campus_sql_demo;
-- Jalankan setelah 04. Objek ini khusus latihan, bukan objek wajib web.
SELECT * FROM v_laporan_terbuka;
CALL cari_laporan_lokasi('LOST','Perpustakaan');
SELECT hari_sejak_kejadian('2026-11-16','2026-11-19') AS selisih_hari;
-- View/procedure: satu laporan Kunci loker contoh. Function: 3.

-- Trigger berjalan otomatis ketika status report berubah.
SET @contoh=(SELECT id FROM report WHERE title='Kunci loker contoh');
START TRANSACTION;
UPDATE report SET status='CANCELLED',version=version+1 WHERE id=@contoh;
SELECT status_lama,status_baru FROM audit_status_lab WHERE report_id=@contoh;
ROLLBACK;
SELECT status FROM report WHERE id=@contoh;
SELECT COUNT(*) AS audit_tersisa FROM audit_status_lab WHERE report_id=@contoh;
-- Selama transaksi: OPEN -> CANCELLED. Sesudah rollback: OPEN dan audit 0.
