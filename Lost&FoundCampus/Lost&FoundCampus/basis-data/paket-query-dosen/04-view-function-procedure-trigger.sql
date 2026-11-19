USE campus_sql_demo;

-- Objek tambahan untuk praktikum di atas skema aplikasi, setelah migrasi.
CREATE OR REPLACE SQL SECURITY DEFINER VIEW v_laporan_terbuka AS
SELECT r.id, r.kind, r.title, r.status, c.name AS kategori,
       l.name AS lokasi, r.occurred_at
FROM report AS r
JOIN master_option AS c ON r.category_id = c.id AND c.kind = 'CATEGORY'
JOIN master_option AS l ON r.location_id = l.id AND l.kind = 'LOCATION'
WHERE r.status = 'OPEN';

-- Hanya berisi operasi perhitungan, tanpa membaca tabel.
DROP FUNCTION IF EXISTS hari_sejak_kejadian;
CREATE FUNCTION hari_sejak_kejadian(tanggal_kejadian DATE, tanggal_acuan DATE)
RETURNS INT DETERMINISTIC NO SQL
RETURN DATEDIFF(tanggal_acuan, tanggal_kejadian);

DROP PROCEDURE IF EXISTS cari_laporan_lokasi;
CREATE PROCEDURE cari_laporan_lokasi(IN jenis VARCHAR(20), IN nama_lokasi VARCHAR(100))
READS SQL DATA
SELECT id, title, kategori, lokasi
FROM v_laporan_terbuka
WHERE kind = jenis AND lokasi = nama_lokasi
ORDER BY occurred_at DESC, id DESC;

CREATE TABLE IF NOT EXISTS audit_status_lab (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    report_id BIGINT NOT NULL,
    status_lama VARCHAR(25) NOT NULL,
    status_baru VARCHAR(25) NOT NULL,
    dicatat TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (report_id) REFERENCES report(id)
) ENGINE=InnoDB;

-- INSERT ... SELECT ... WHERE menulis hanya saat status berubah.
DROP TRIGGER IF EXISTS catat_status_laporan;
CREATE TRIGGER catat_status_laporan AFTER UPDATE ON report
FOR EACH ROW INSERT INTO audit_status_lab(report_id, status_lama, status_baru)
SELECT NEW.id, OLD.status, NEW.status WHERE OLD.status <> NEW.status;
