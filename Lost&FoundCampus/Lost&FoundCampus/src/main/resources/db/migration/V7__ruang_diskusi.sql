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

