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
