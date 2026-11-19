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
    public record Ringkasan(long jumlah, Double rataRata) {}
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

    public Optional<Penilaian> lihatDari(Long klaim, Long pemberi) {
        return database.query(
            "SELECT skor, ulasan FROM penilaian_pengguna WHERE klaim_id=? AND pemberi_id=?",
            (row, index) -> new Penilaian(row.getInt(1), row.getString(2)), klaim, pemberi)
            .stream().findFirst();
    }

    public Ringkasan ringkasan(Long penerima) {
        return database.queryForObject(
            "SELECT COUNT(*), AVG(skor) FROM penilaian_pengguna WHERE penerima_id=?",
            (row, index) -> {
                long jumlah = row.getLong(1);
                return new Ringkasan(jumlah, jumlah == 0 ? null : row.getDouble(2));
            }, penerima);
    }

    public Optional<Pengguna> pasangan(Claim klaim, Pengguna pengguna) {
        if (pengguna == null || pengguna.isAdmin()) return Optional.empty();
        Pengguna pemilik = klaim.getLost().getOwner();
        Pengguna penemu = klaim.getFound().getOwner();
        if (pemilik.getIdPengguna().equals(penemu.getIdPengguna())) return Optional.empty();
        if (pemilik.getIdPengguna().equals(pengguna.getIdPengguna())) return Optional.of(penemu);
        if (penemu.getIdPengguna().equals(pengguna.getIdPengguna())) return Optional.of(pemilik);
        return Optional.empty();
    }

    @Transactional
    public void simpan(Long id, Pengguna pengguna, int skor, String ulasan) {
        Claim klaim=claims.lockById(id).orElseThrow(()->new IllegalArgumentException("Klaim tidak ditemukan."));
        Pengguna penerima = pasangan(klaim, pengguna)
            .orElseThrow(() -> new AccessDeniedException("Penilaian hanya tersedia untuk pemilik dan penemu yang terkait."));
        if (klaim.getStatus()!=ClaimStatus.COMPLETED)
            throw new IllegalArgumentException("Rating tersedia setelah serah terima.");
        ulasan = ulasan == null ? "" : ulasan.strip();
        if (skor<1 || skor>5 || ulasan.length()>1000)
            throw new IllegalArgumentException("Pilih skor 1–5 dan ulasan maksimal 1000 karakter.");
        if (lihatDari(id, pengguna.getIdPengguna()).isPresent())
            throw new IllegalArgumentException("Anda sudah memberikan penilaian untuk serah terima ini.");
        database.update(
            "INSERT INTO penilaian_pengguna (klaim_id,pemberi_id,penerima_id,skor,ulasan,dikirim) VALUES (?,?,?,?,?,CURRENT_TIMESTAMP)",
            id, pengguna.getIdPengguna(), penerima.getIdPengguna(), skor, ulasan);
    }
}
