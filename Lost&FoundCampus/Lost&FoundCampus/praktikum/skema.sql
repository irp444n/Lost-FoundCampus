CREATE DATABASE lost_and_found_campus;
USE lost_and_found_campus;

CREATE TABLE pengguna (
    id_pengguna CHAR(6) NOT NULL,
    nama VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    password VARCHAR(255) NOT NULL,
    role ENUM('pelapor', 'admin') NOT NULL,
    PRIMARY KEY (id_pengguna),
    UNIQUE (email)
);

CREATE TABLE pelapor (
    id_pengguna CHAR(6) NOT NULL,
    nim_nip VARCHAR(20) NOT NULL,
    PRIMARY KEY (id_pengguna),
    FOREIGN KEY (id_pengguna) REFERENCES pengguna(id_pengguna)   ON DELETE CASCADE ON UPDATE CASCADE,
    UNIQUE (nim_nip)
);

CREATE TABLE admin (
        id_pengguna CHAR(6) NOT NULL,
    nim_nip VARCHAR(20) NOT NULL,
    status_aktif BOOLEAN DEFAULT TRUE,
    PRIMARY KEY (id_pengguna),
    FOREIGN KEY (id_pengguna) REFERENCES pengguna(id_pengguna)   ON DELETE CASCADE ON UPDATE CASCADE,
    UNIQUE (nim_nip)
);

CREATE TABLE kategori (
    id_kategori CHAR(4) NOT NULL,
    nama_kategori VARCHAR(50) NOT NULL,
    PRIMARY KEY (id_kategori),
    UNIQUE (nama_kategori)
);

CREATE TABLE lokasi (
    id_lokasi CHAR(4) NOT NULL,
    nama_gedung VARCHAR(100) NOT NULL,
    lantai VARCHAR(10) NOT NULL,
    detail_area VARCHAR(100),
    PRIMARY KEY (id_lokasi)
);

CREATE TABLE barang (
    id_barang CHAR(7) NOT NULL,
    nama_barang VARCHAR(100) NOT NULL,
    deskripsi_fisik TEXT,
    foto_barang VARCHAR(255),
    status_barang ENUM('Hilang', 'Ditemukan', 'Dalam Proses Klaim', 'Selesai') NOT NULL,
    id_kategori CHAR(4) NOT NULL,
    PRIMARY KEY (id_barang),
    FOREIGN KEY (id_kategori) REFERENCES kategori(id_kategori)   ON DELETE RESTRICT ON UPDATE CASCADE
);

CREATE TABLE laporan_hilang (
    id_laporan_hilang CHAR(7) NOT NULL,
    tanggal_laporan DATETIME NOT NULL,
    waktu_kejadian DATETIME NOT NULL,
    status_laporan ENUM('Aktif', 'Selesai') NOT NULL,
    id_pengguna CHAR(6) NOT NULL,
    id_barang CHAR(7) NOT NULL,
    id_lokasi CHAR(4) NOT NULL,
    PRIMARY KEY (id_laporan_hilang),
    UNIQUE (id_barang),
    FOREIGN KEY (id_pengguna) REFERENCES pelapor(id_pengguna),
    FOREIGN KEY (id_barang) REFERENCES barang(id_barang),
    FOREIGN KEY (id_lokasi) REFERENCES lokasi(id_lokasi)
);

CREATE TABLE laporan_temuan (
    id_laporan_temuan CHAR(7) NOT NULL,
    tanggal_laporan DATETIME NOT NULL,
    waktu_kejadian DATETIME NOT NULL,
    status_laporan ENUM('Aktif', 'Selesai') NOT NULL,
    id_pengguna CHAR(6) NOT NULL,
    id_barang CHAR(7) NOT NULL,
    id_lokasi CHAR(4) NOT NULL,
    PRIMARY KEY (id_laporan_temuan),
    UNIQUE (id_barang),
    FOREIGN KEY (id_pengguna) REFERENCES pelapor(id_pengguna),
    FOREIGN KEY (id_barang) REFERENCES barang(id_barang),
    FOREIGN KEY (id_lokasi) REFERENCES lokasi(id_lokasi)
);

CREATE TABLE klaim (
    id_klaim CHAR(7) NOT NULL,
    tanggal_klaim DATETIME NOT NULL,
    bukti_kepemilikan TEXT NOT NULL,
    status_verifikasi ENUM('Pending', 'Disetujui', 'Ditolak') NOT NULL,
    tanggal_verifikasi DATETIME,
    id_laporan_hilang CHAR(7) NOT NULL,
    id_laporan_temuan CHAR(7) NOT NULL,
    PRIMARY KEY (id_klaim),
    UNIQUE (id_laporan_hilang,
    id_laporan_temuan),
    FOREIGN KEY (id_laporan_hilang) REFERENCES laporan_hilang(id_laporan_hilang),
    FOREIGN KEY (id_laporan_temuan) REFERENCES laporan_temuan(id_laporan_temuan)
);

CREATE TABLE notifikasi (
    id_notifikasi CHAR(8) NOT NULL,
    isi_pesan TEXT NOT NULL,
    tanggal_kirim DATETIME NOT NULL,
    status_baca ENUM('Belum Dibaca', 'Sudah Dibaca') NOT NULL,
    id_pengguna CHAR(6) NOT NULL,
    id_klaim CHAR(7),
    PRIMARY KEY (id_notifikasi),
    FOREIGN KEY (id_pengguna) REFERENCES pengguna(id_pengguna),
    FOREIGN KEY (id_klaim) REFERENCES klaim(id_klaim) ON DELETE SET NULL
);

CREATE TABLE rating (
    id_rating CHAR(7) NOT NULL,
    skor_rating TINYINT NOT NULL CHECK (skor_rating >= 1 AND skor_rating <= 5),
    ulasan TEXT,
    tanggal_rating DATETIME NOT NULL,
    id_klaim CHAR(7) NOT NULL,
    id_pengguna CHAR(6) NOT NULL,
    PRIMARY KEY (id_rating),
    UNIQUE (id_klaim),
    FOREIGN KEY (id_klaim) REFERENCES klaim(id_klaim) ON DELETE CASCADE,
    FOREIGN KEY (id_pengguna) REFERENCES pengguna(id_pengguna)
);
