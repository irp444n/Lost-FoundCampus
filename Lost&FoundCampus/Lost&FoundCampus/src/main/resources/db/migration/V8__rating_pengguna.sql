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
