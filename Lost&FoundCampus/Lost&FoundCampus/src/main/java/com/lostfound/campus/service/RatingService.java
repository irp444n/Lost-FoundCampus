package com.lostfound.campus.service;

import com.lostfound.campus.model.*;
import com.lostfound.campus.repository.ClaimRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

@Service
public class RatingService {
    public record Penilaian(int skor, String ulasan) {}
    private final JdbcTemplate database;
    private final ClaimRepository claims;

    public RatingService(JdbcTemplate database, ClaimRepository claims) {
        this.database=database;
        this.claims=claims;
    }

    public Optional<Penilaian> lihat(Long klaim) {
        return database.query("SELECT skor_rating, ulasan FROM rating WHERE id_klaim=?",
            (row, index) -> new Penilaian(row.getInt(1),row.getString(2)),klaim).stream().findFirst();
    }

    @Transactional
    public void simpan(Long id, Pengguna pengguna, int skor, String ulasan) {
        Claim klaim=claims.lockById(id).orElseThrow(()->new IllegalArgumentException("Klaim tidak ditemukan."));
        if (!klaim.getLost().getOwner().getIdPengguna().equals(pengguna.getIdPengguna()))
            throw new AccessDeniedException("Hanya pengaju klaim yang dapat menilai.");
        if (klaim.getStatus()!=ClaimStatus.COMPLETED)
            throw new IllegalArgumentException("Rating tersedia setelah serah terima.");
        if (skor<1 || skor>5 || ulasan.length()>1000)
            throw new IllegalArgumentException("Pilih skor 1–5 dan ulasan maksimal 1000 karakter.");
        if (lihat(id).isPresent()) throw new IllegalArgumentException("Klaim ini sudah dinilai.");
        database.update("INSERT INTO rating (id_klaim,id_pengguna,skor_rating,ulasan,tanggal_rating) VALUES (?,?,?,?,CURRENT_TIMESTAMP)",
            id,pengguna.getIdPengguna(),skor,ulasan.strip());
    }
}
