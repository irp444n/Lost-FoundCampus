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
