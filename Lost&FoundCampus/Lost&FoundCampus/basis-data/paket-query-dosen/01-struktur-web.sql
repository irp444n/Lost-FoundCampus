-- CampusFound: struktur fisik web sampai migrasi V8.
-- Sumber: src/main/resources/db/migration/V1..V8 (disalin berurutan).
-- Khusus MySQL 8.4 / HeidiSQL. Jalankan sekali pada database demo baru.
-- Jika CREATE DATABASE gagal karena nama sudah ada, HENTIKAN; jangan lanjut.
-- Tidak memakai atau menghapus database operasional campusfound.
CREATE DATABASE campus_sql_demo CHARACTER SET utf8mb4;
USE campus_sql_demo;
SELECT DATABASE() AS database_terpilih;
-- Sumber: V1__accounts.sql
CREATE TABLE pengguna (
 id_pengguna BIGINT AUTO_INCREMENT PRIMARY KEY,
 nama VARCHAR(100) NOT NULL,
 email VARCHAR(150) NOT NULL UNIQUE,
 password_hash VARCHAR(255) NOT NULL,
 no_whatsapp VARCHAR(20) NOT NULL,
 role VARCHAR(20) NOT NULL,
 status_akun VARCHAR(20) NOT NULL,
 CONSTRAINT ck_user_role CHECK (role IN ('pelapor','admin')),
 CONSTRAINT ck_user_status CHECK (status_akun IN ('aktif','nonaktif'))
);
CREATE TABLE pelapor (
 id_pengguna BIGINT PRIMARY KEY,
 tipe_pelapor VARCHAR(20) NOT NULL,
 nomor_induk VARCHAR(30) NOT NULL UNIQUE,
 unit_asal VARCHAR(150) NOT NULL,
 FOREIGN KEY (id_pengguna) REFERENCES pengguna(id_pengguna)
);


-- Sumber: V2__reports_and_claims.sql
CREATE TABLE master_option (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,
 kind VARCHAR(20) NOT NULL,
 name VARCHAR(100) NOT NULL,
 active BOOLEAN NOT NULL DEFAULT TRUE,
 UNIQUE(kind, name),
 CHECK (kind IN ('CATEGORY','LOCATION'))
);
INSERT INTO master_option(kind,name,active) VALUES
 ('CATEGORY','Elektronik',TRUE),('CATEGORY','Dompet & tas',TRUE),
 ('CATEGORY','Kartu & dokumen',TRUE),('CATEGORY','Kunci',TRUE),
 ('CATEGORY','Pakaian & aksesori',TRUE),('CATEGORY','Buku & alat tulis',TRUE),
 ('CATEGORY','Lainnya',TRUE),
 ('LOCATION','Perpustakaan',TRUE),('LOCATION','Gedung perkuliahan',TRUE),
 ('LOCATION','Kantin',TRUE),('LOCATION','Area parkir',TRUE),
 ('LOCATION','Gedung rektorat',TRUE),('LOCATION','Fasilitas olahraga',TRUE),
 ('LOCATION','Pos keamanan',TRUE),('LOCATION','Area kampus lainnya',TRUE);
CREATE TABLE report (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,
 version BIGINT NOT NULL DEFAULT 0,
 owner_id BIGINT NOT NULL,
 kind VARCHAR(20) NOT NULL,
 title VARCHAR(100) NOT NULL,
 description VARCHAR(2000) NOT NULL,
 category_id BIGINT NOT NULL,
 location_id BIGINT NOT NULL,
 location_detail VARCHAR(150) NOT NULL,
 color VARCHAR(50) NOT NULL,
 brand VARCHAR(80) NOT NULL,
 secret_detail VARCHAR(1000) NOT NULL,
 storage_note VARCHAR(150) NOT NULL,
 occurred_at TIMESTAMP NOT NULL,
 created_at TIMESTAMP NOT NULL,
 status VARCHAR(25) NOT NULL,
 FOREIGN KEY(owner_id) REFERENCES pengguna(id_pengguna),
 FOREIGN KEY(category_id) REFERENCES master_option(id),
 FOREIGN KEY(location_id) REFERENCES master_option(id),
 CHECK(kind IN ('LOST','FOUND')),
 CHECK(status IN ('OPEN','IN_REVIEW','COMPLETED','CANCELLED'))
);
CREATE INDEX idx_report_search ON report(status,kind,category_id,location_id,occurred_at);
CREATE INDEX idx_report_owner ON report(owner_id,created_at);
CREATE TABLE report_photo (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,
 report_id BIGINT NOT NULL,
 data MEDIUMBLOB NOT NULL,
 FOREIGN KEY(report_id) REFERENCES report(id)
);
CREATE TABLE claim (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,
 version BIGINT NOT NULL DEFAULT 0,
 lost_id BIGINT NOT NULL,
 found_id BIGINT NOT NULL,
 evidence VARCHAR(2000) NOT NULL,
 status VARCHAR(25) NOT NULL,
 note VARCHAR(1000) NOT NULL,
 recipient VARCHAR(100) NOT NULL,
 reviewer_id BIGINT,
 created_at TIMESTAMP NOT NULL,
 reviewed_at TIMESTAMP,
 completed_at TIMESTAMP,
 UNIQUE(lost_id,found_id),
 FOREIGN KEY(lost_id) REFERENCES report(id),
 FOREIGN KEY(found_id) REFERENCES report(id),
 FOREIGN KEY(reviewer_id) REFERENCES pengguna(id_pengguna),
 CHECK(status IN ('PENDING','APPROVED','REJECTED','COMPLETED','CANCELLED'))
);
CREATE INDEX idx_claim_queue ON claim(status,created_at);
CREATE TABLE match_suggestion (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,
 lost_id BIGINT NOT NULL,
 found_id BIGINT NOT NULL,
 score INT NOT NULL,
 reasons VARCHAR(500) NOT NULL,
 UNIQUE(lost_id,found_id),
 FOREIGN KEY(lost_id) REFERENCES report(id),
 FOREIGN KEY(found_id) REFERENCES report(id)
);
CREATE TABLE notification (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,
 user_id BIGINT NOT NULL,
 message VARCHAR(500) NOT NULL,
 target VARCHAR(150) NOT NULL,
 is_read BOOLEAN NOT NULL,
 created_at TIMESTAMP NOT NULL,
 FOREIGN KEY(user_id) REFERENCES pengguna(id_pengguna)
);
CREATE INDEX idx_notification_user ON notification(user_id,is_read,created_at);
CREATE TABLE activity (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,
 actor_id BIGINT NOT NULL,
 action VARCHAR(100) NOT NULL,
 target VARCHAR(150) NOT NULL,
 created_at TIMESTAMP NOT NULL,
 FOREIGN KEY(actor_id) REFERENCES pengguna(id_pengguna)
);


-- Sumber: V3__rating_klaim.sql
CREATE TABLE rating (
    id_rating BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_klaim BIGINT NOT NULL UNIQUE,
    id_pengguna BIGINT NOT NULL,
    skor_rating INT NOT NULL CHECK (skor_rating BETWEEN 1 AND 5),
    ulasan VARCHAR(1000) NOT NULL,
    tanggal_rating TIMESTAMP NOT NULL,
    FOREIGN KEY (id_klaim) REFERENCES claim(id) ON DELETE CASCADE,
    FOREIGN KEY (id_pengguna) REFERENCES pengguna(id_pengguna)
);


-- Sumber: V4__versi_pencocokan.sql
CREATE TABLE versi_pencocokan (
    id INT PRIMARY KEY,
    versi INT NOT NULL
);
INSERT INTO versi_pencocokan (id, versi) VALUES (1, 0);


-- Sumber: V5__aktifkan_pendaftar.sql
-- Versi lama mencatat penonaktifan tanpa ID target. Jika ada tindakan
-- tersebut, akun lama yang ambigu tetap memerlukan pemeriksaan petugas.
UPDATE pengguna SET status_akun = 'aktif'
WHERE role = 'pelapor' AND status_akun = 'nonaktif'
  AND EXISTS (SELECT 1 FROM pelapor WHERE pelapor.id_pengguna = pengguna.id_pengguna)
  AND NOT EXISTS (SELECT 1 FROM activity WHERE action = 'Menonaktifkan akun');


-- Sumber: V6__pesan_klaim.sql
CREATE TABLE pesan_klaim (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    claim_id BIGINT NOT NULL,
    pengirim_id BIGINT NOT NULL,
    isi VARCHAR(1000) NOT NULL,
    dikirim TIMESTAMP NOT NULL,
    FOREIGN KEY (claim_id) REFERENCES claim(id) ON DELETE CASCADE,
    FOREIGN KEY (pengirim_id) REFERENCES pengguna(id_pengguna)
);
CREATE INDEX idx_pesan_per_klaim ON pesan_klaim(claim_id, id);


-- Sumber: V7__ruang_diskusi.sql
CREATE TABLE ruang_diskusi (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    lost_id BIGINT NOT NULL,
    found_id BIGINT NOT NULL,
    dibuat TIMESTAMP NOT NULL,
    UNIQUE(lost_id, found_id),
    FOREIGN KEY(lost_id) REFERENCES report(id) ON DELETE CASCADE,
    FOREIGN KEY(found_id) REFERENCES report(id) ON DELETE CASCADE
);
CREATE TABLE pesan_diskusi (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ruang_id BIGINT NOT NULL,
    pengirim_id BIGINT NOT NULL,
    request_id VARCHAR(36) NOT NULL,
    isi VARCHAR(1000) NOT NULL,
    dikirim TIMESTAMP NOT NULL,
    UNIQUE(ruang_id, pengirim_id, request_id),
    FOREIGN KEY(ruang_id) REFERENCES ruang_diskusi(id) ON DELETE CASCADE,
    FOREIGN KEY(pengirim_id) REFERENCES pengguna(id_pengguna)
);
CREATE INDEX idx_pesan_diskusi ON pesan_diskusi(ruang_id, id);
INSERT INTO ruang_diskusi(lost_id, found_id, dibuat)
SELECT lost_id, found_id, CURRENT_TIMESTAMP FROM match_suggestion;
INSERT INTO ruang_diskusi(lost_id, found_id, dibuat)
SELECT c.lost_id, c.found_id, CURRENT_TIMESTAMP FROM claim c
WHERE NOT EXISTS (SELECT 1 FROM ruang_diskusi r WHERE r.lost_id=c.lost_id AND r.found_id=c.found_id);



-- Sumber: V8__rating_pengguna.sql
-- Rating layanan terdahulu tetap tersimpan di rating.
-- Setiap pihak pada serah terima selesai dapat menilai pihak lainnya sekali.
CREATE TABLE penilaian_pengguna (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    klaim_id BIGINT NOT NULL,
    pemberi_id BIGINT NOT NULL,
    penerima_id BIGINT NOT NULL,
    skor INT NOT NULL,
    ulasan VARCHAR(1000) NOT NULL,
    dikirim TIMESTAMP NOT NULL,
    CONSTRAINT uk_penilaian_pemberi UNIQUE (klaim_id, pemberi_id),
    CONSTRAINT ck_penilaian_skor CHECK (skor BETWEEN 1 AND 5),
    CONSTRAINT ck_penilaian_pihak CHECK (pemberi_id <> penerima_id),
    FOREIGN KEY (klaim_id) REFERENCES claim(id) ON DELETE CASCADE,
    FOREIGN KEY (pemberi_id) REFERENCES pengguna(id_pengguna),
    FOREIGN KEY (penerima_id) REFERENCES pengguna(id_pengguna)
);
CREATE INDEX idx_penilaian_penerima ON penilaian_pengguna(penerima_id);
