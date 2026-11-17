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
