package com.lostfound.campus.service;

import com.lostfound.campus.model.Claim;
import com.lostfound.campus.model.ClaimStatus;
import com.lostfound.campus.model.Pengguna;
import com.lostfound.campus.repository.ClaimRepository;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PercakapanKlaim {
    public record Pesan(long id, String nama, String isi, LocalDateTime dikirim) {}
    public record Halaman(List<Pesan> daftar, Long sebelum) {}
    private static final int UKURAN = 20;
    private final JdbcTemplate db;
    private final ClaimRepository klaim;
    private final Events events;

    public PercakapanKlaim(JdbcTemplate db, ClaimRepository klaim, Events events) {
        this.db = db;
        this.klaim = klaim;
        this.events = events;
    }

    private boolean peserta(Claim c, Pengguna u) {
        return c.getLost().getOwner().getIdPengguna().equals(u.getIdPengguna())
            || c.getFound().getOwner().getIdPengguna().equals(u.getIdPengguna());
    }

    public boolean dapatMembaca(Claim c, Pengguna u) {
        return peserta(c, u) && (c.getStatus() == ClaimStatus.APPROVED || c.getStatus() == ClaimStatus.COMPLETED);
    }

    public Halaman baca(Claim c, Pengguna u, Long sebelum) {
        if (!dapatMembaca(c, u)) throw new AccessDeniedException("Percakapan hanya tersedia untuk kedua pelapor.");
        List<Pesan> baris = new ArrayList<>(db.query("""
            SELECT p.id, u.nama, p.isi, p.dikirim
            FROM pesan_klaim p JOIN pengguna u ON u.id_pengguna = p.pengirim_id
            WHERE p.claim_id = ? AND p.id < ? ORDER BY p.id DESC LIMIT ?
            """, (rs, i) -> new Pesan(rs.getLong(1), rs.getString(2), rs.getString(3),
                rs.getObject(4, LocalDateTime.class)), c.getId(), sebelum == null ? Long.MAX_VALUE : sebelum, UKURAN + 1));
        boolean adaSebelumnya = baris.size() > UKURAN;
        if (adaSebelumnya) baris.remove(UKURAN);
        Collections.reverse(baris);
        return new Halaman(baris, adaSebelumnya ? baris.get(0).id() : null);
    }

    @Transactional
    public void kirim(long id, Pengguna pengirim, String isi) {
        Claim c = klaim.lockById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!peserta(c, pengirim)) throw new AccessDeniedException("Hanya kedua pelapor yang dapat mengirim pesan.");
        if (c.getStatus() != ClaimStatus.APPROVED) throw new IllegalArgumentException("Pesan dapat dikirim selama menunggu serah terima.");
        String teks = isi.strip();
        if (teks.isEmpty() || teks.length() > 1000) throw new IllegalArgumentException("Isi pesan harus 1 sampai 1000 karakter.");
        db.update("INSERT INTO pesan_klaim(claim_id, pengirim_id, isi, dikirim) VALUES (?, ?, ?, CURRENT_TIMESTAMP)",
            id, pengirim.getIdPengguna(), teks);
        Pengguna pemilik = c.getLost().getOwner();
        Pengguna penerima = pemilik.getIdPengguna().equals(pengirim.getIdPengguna()) ? c.getFound().getOwner() : pemilik;
        events.notify(penerima, "Ada pesan baru tentang serah terima " + c.getCode() + ".", "/klaim/" + id + "#percakapan");
    }
}
