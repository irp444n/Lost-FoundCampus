package com.lostfound.campus.service;

import com.lostfound.campus.model.Pengguna;
import com.lostfound.campus.model.Report;
import com.lostfound.campus.repository.PenggunaRepository;
import java.time.LocalDateTime;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RuangDiskusi {
    public record Ruang(long id, long lostId, long foundId, long pemilikId, long penemuId,
                        String barangHilang, String barangTemuan, String pemilik, String penemu,
                        String statusHilang, String statusTemuan, Long claimId, String statusKlaim) {
        public boolean dapatMengirim() {
            if (claimId != null) return "PENDING".equals(statusKlaim) || "APPROVED".equals(statusKlaim);
            return "OPEN".equals(statusHilang) && "OPEN".equals(statusTemuan);
        }
        public boolean dapatMelihatLaporan(String status, long ownerId, Pengguna user) {
            return ownerId==user.getIdPengguna() || user.isAdmin()
                || "OPEN".equals(status) || "IN_REVIEW".equals(status)
                || ("COMPLETED".equals(status) && "COMPLETED".equals(statusKlaim));
        }
        public String statusDiskusi() {
            if (claimId != null) return switch (statusKlaim) {
                case "PENDING" -> "Klaim menunggu pemeriksaan petugas";
                case "APPROVED" -> "Klaim disetujui, diskusikan serah terima";
                case "COMPLETED" -> "Serah terima selesai";
                case "REJECTED" -> "Klaim ditolak";
                case "CANCELLED" -> "Klaim dibatalkan";
                default -> "Riwayat diskusi";
            };
            return dapatMengirim() ? "Diskusi terbuka sebelum pengajuan klaim" : "Salah satu laporan sedang diproses atau sudah ditutup";
        }
    }
    public record Pesan(long id, String nama, String isi, LocalDateTime dikirim) {}
    public record Halaman(List<Pesan> daftar, Long sebelum) {}
    private static final int UKURAN = 20;
    private static final String PILIH = """
        SELECT r.id,r.lost_id,r.found_id,l.owner_id AS pemilik_id,f.owner_id AS penemu_id,
          l.title AS barang_hilang,f.title AS barang_temuan,u.nama AS pemilik,v.nama AS penemu,
          l.status AS status_hilang,f.status AS status_temuan,c.id AS claim_id,c.status AS status_klaim
        FROM ruang_diskusi r JOIN report l ON l.id=r.lost_id JOIN report f ON f.id=r.found_id
        JOIN pengguna u ON u.id_pengguna=l.owner_id JOIN pengguna v ON v.id_pengguna=f.owner_id
        LEFT JOIN claim c ON c.lost_id=r.lost_id AND c.found_id=r.found_id
        """;
    private static final RowMapper<Ruang> PEMETA = (rs, i) -> new Ruang(rs.getLong("id"),rs.getLong("lost_id"),
        rs.getLong("found_id"),rs.getLong("pemilik_id"),rs.getLong("penemu_id"),rs.getString("barang_hilang"),
        rs.getString("barang_temuan"),rs.getString("pemilik"),rs.getString("penemu"),rs.getString("status_hilang"),
        rs.getString("status_temuan"),rs.getObject("claim_id",Long.class),rs.getString("status_klaim"));
    private final JdbcTemplate db;
    private final PenggunaRepository pengguna;
    private final Events events;

    public RuangDiskusi(JdbcTemplate db, PenggunaRepository pengguna, Events events) {
        this.db=db; this.pengguna=pengguna; this.events=events;
    }

    // Pair uniqueness makes recalculation and concurrent creation idempotent.
    @Transactional
    public long pastikan(Report hilang, Report temuan) {
        return pastikan(hilang.getId(),temuan.getId());
    }

    private long pastikan(long lostId, long foundId) {
        db.update("""
            INSERT INTO ruang_diskusi(lost_id,found_id,dibuat) VALUES (?,?,CURRENT_TIMESTAMP)
            ON DUPLICATE KEY UPDATE lost_id=VALUES(lost_id)
            """,lostId,foundId);
        return db.queryForObject("SELECT id FROM ruang_diskusi WHERE lost_id=? AND found_id=? FOR UPDATE",Long.class,lostId,foundId);
    }

    @Transactional
    public long buka(long lostId, long foundId, Pengguna user) {
        if (!"aktif".equals(user.getStatusAkun())) throw new AccessDeniedException("Akun tidak aktif.");
        List<Ruang> existing=db.query(PILIH+" WHERE r.lost_id=? AND r.found_id=?",PEMETA,lostId,foundId);
        if (!existing.isEmpty()) {
            requirePeserta(existing.get(0),user);
            return existing.get(0).id();
        }
        Integer cocok=db.queryForObject("""
            SELECT COUNT(*) FROM match_suggestion m JOIN report l ON l.id=m.lost_id
            JOIN report f ON f.id=m.found_id
            WHERE m.lost_id=? AND m.found_id=? AND (l.owner_id=? OR f.owner_id=?)
            """,Integer.class,lostId,foundId,user.getIdPengguna(),user.getIdPengguna());
        Integer klaim=db.queryForObject("""
            SELECT COUNT(*) FROM claim c JOIN report l ON l.id=c.lost_id
            JOIN report f ON f.id=c.found_id
            WHERE c.lost_id=? AND c.found_id=? AND (l.owner_id=? OR f.owner_id=?)
            """,Integer.class,lostId,foundId,user.getIdPengguna(),user.getIdPengguna());
        if (cocok==0 && klaim==0) throw new AccessDeniedException("Diskusi tersedia untuk peserta pasangan laporan.");
        return pastikan(lostId,foundId);
    }

    public List<Ruang> daftar(Pengguna user, int page) {
        return db.query(PILIH+" WHERE l.owner_id=? OR f.owner_id=? ORDER BY r.id DESC LIMIT 21 OFFSET ?",
            PEMETA,user.getIdPengguna(),user.getIdPengguna(),Math.max(0,page)*20L);
    }

    public Ruang lihat(long id, Pengguna user) {
        Ruang ruang=db.query(PILIH+" WHERE r.id=?",PEMETA,id).stream().findFirst()
            .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
        requirePeserta(ruang,user);
        return ruang;
    }

    private void requirePeserta(Ruang ruang,Pengguna user) {
        if (!"aktif".equals(user.getStatusAkun()) ||
            (ruang.pemilikId()!=user.getIdPengguna() && ruang.penemuId()!=user.getIdPengguna()))
            throw new AccessDeniedException("Diskusi hanya dapat dibaca kedua pelapor.");
    }

    public Halaman baca(long id, Pengguna user, Long sebelum) {
        lihat(id,user);
        List<Pesan> pesan=new ArrayList<>(db.query("""
            SELECT p.id,u.nama,p.isi,p.dikirim FROM pesan_diskusi p JOIN pengguna u ON u.id_pengguna=p.pengirim_id
            WHERE p.ruang_id=? AND p.id<? ORDER BY p.id DESC LIMIT ?
            """,(rs,i)->new Pesan(rs.getLong(1),rs.getString(2),rs.getString(3),rs.getObject(4,LocalDateTime.class)),
            id,sebelum==null?Long.MAX_VALUE:sebelum,UKURAN+1));
        boolean lebih=pesan.size()>UKURAN;
        if (lebih) pesan.remove(UKURAN);
        Collections.reverse(pesan);
        return new Halaman(pesan,lebih?pesan.get(0).id():null);
    }

    @Transactional(isolation=Isolation.READ_COMMITTED)
    public void kirim(long id,Pengguna pengirim,String isi,String requestId) {
        Ruang ruang=lihat(id,pengirim);
        // Match the report lock order used by claim transactions.
        db.queryForList("SELECT id FROM report WHERE id IN (?,?) ORDER BY id FOR UPDATE",ruang.lostId(),ruang.foundId());
        db.queryForList("SELECT id FROM ruang_diskusi WHERE id=? FOR UPDATE",id);
        ruang=lihat(id,pengirim);
        String token;
        try { token=UUID.fromString(requestId).toString(); }
        catch (IllegalArgumentException|NullPointerException ex) { throw new IllegalArgumentException("Muat ulang form sebelum mengirim pesan."); }
        String teks=isi==null?"":isi.strip();
        if (teks.isEmpty() || teks.length()>1000) throw new IllegalArgumentException("Isi pesan harus 1 sampai 1000 karakter.");
        List<String> lama=db.queryForList("SELECT isi FROM pesan_diskusi WHERE ruang_id=? AND pengirim_id=? AND request_id=?",
            String.class,id,pengirim.getIdPengguna(),token);
        if (!lama.isEmpty()) {
            if (!lama.get(0).equals(teks)) throw new IllegalArgumentException("Pesan sudah dikirim. Muat ulang untuk menulis pesan berikutnya.");
            return;
        }
        if (!ruang.dapatMengirim()) throw new IllegalArgumentException("Diskusi ini sudah ditutup. Riwayat tetap dapat dibaca.");
        db.update("INSERT INTO pesan_diskusi(ruang_id,pengirim_id,request_id,isi,dikirim) VALUES (?,?,?,?,CURRENT_TIMESTAMP)",
            id,pengirim.getIdPengguna(),token,teks);
        long penerima=ruang.pemilikId()==pengirim.getIdPengguna()?ruang.penemuId():ruang.pemilikId();
        events.notify(pengguna.findById(penerima).orElseThrow(),"Ada pesan baru pada diskusi kecocokan barang.","/diskusi/"+id);
    }
}

