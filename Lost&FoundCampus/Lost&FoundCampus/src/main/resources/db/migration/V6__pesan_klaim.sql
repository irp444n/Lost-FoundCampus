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
