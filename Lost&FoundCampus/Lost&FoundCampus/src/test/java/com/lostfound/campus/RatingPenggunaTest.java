package com.lostfound.campus;

import com.lostfound.campus.model.*;
import com.lostfound.campus.repository.*;
import com.lostfound.campus.service.RatingService;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class RatingPenggunaTest {
    @Autowired RatingService ratings;
    @Autowired PenggunaRepository users;
    @Autowired ReportRepository reports;
    @Autowired ClaimRepository claims;
    @Autowired MasterOptionRepository options;
    @Autowired JdbcTemplate database;
    private Pengguna pemilik;
    private Pengguna penemu;
    private Claim klaim;

    @BeforeEach void siapkanSerahTerima() {
        pemilik = pengguna("Pemilik");
        penemu = pengguna("Penemu");
        klaim = new Claim();
        klaim.setLost(laporan(pemilik, ReportKind.LOST));
        klaim.setFound(laporan(penemu, ReportKind.FOUND));
        klaim.setEvidence("Bukti kepemilikan untuk data pengujian.");
        klaim.setStatus(ClaimStatus.COMPLETED);
        klaim = claims.saveAndFlush(klaim);
    }

    private Pengguna pengguna(String nama) {
        return users.save(new Pengguna(nama, UUID.randomUUID() + "@campus.test", "fixture", ""));
    }

    private Report laporan(Pengguna pengguna, ReportKind jenis) {
        Report r = new Report();
        r.setOwner(pengguna);
        r.setKind(jenis);
        r.setTitle("Kunci uji penilaian");
        r.setDescription("Gantungan kunci dari data uji.");
        r.setCategory(options.findByKindAndActiveTrueOrderByName("CATEGORY").get(0));
        r.setLocation(options.findByKindAndActiveTrueOrderByName("LOCATION").get(0));
        r.setOccurredAt(LocalDateTime.of(2026, 1, 1, 10, 0));
        r.setStatus(ReportStatus.COMPLETED);
        return reports.save(r);
    }

    @Test void keduaPesertaMenilaiPasangannyaDanRingkasanDihitungPerPenerima() {
        ratings.simpan(klaim.getId(), pemilik, 5, "Terima kasih");
        ratings.simpan(klaim.getId(), penemu, 4, "Tepat waktu");
        assertThat(ratings.ringkasan(penemu.getIdPengguna()))
            .isEqualTo(new RatingService.Ringkasan(1, 5.0));
        assertThat(ratings.ringkasan(pemilik.getIdPengguna()))
            .isEqualTo(new RatingService.Ringkasan(1, 4.0));
        assertThat(ratings.lihatDari(klaim.getId(), pemilik.getIdPengguna()).orElseThrow().ulasan())
            .isEqualTo("Terima kasih");
    }

    @Test void ulasanLayananLamaTetapTerbacaDanTidakMasukReputasiPengguna() {
        database.update(
            "INSERT INTO rating(id_klaim,id_pengguna,skor_rating,ulasan,tanggal_rating) VALUES(?,?,?,?,CURRENT_TIMESTAMP)",
            klaim.getId(), pemilik.getIdPengguna(), 2, "Penilaian layanan lama");
        assertThat(ratings.lihat(klaim.getId()).orElseThrow().skor()).isEqualTo(2);
        assertThat(ratings.ringkasan(penemu.getIdPengguna()))
            .isEqualTo(new RatingService.Ringkasan(0, null));
        ratings.simpan(klaim.getId(), pemilik, 5, "Penemu membantu");
        assertThat(ratings.ringkasan(penemu.getIdPengguna()).rataRata()).isEqualTo(5.0);
    }

    @Test void penilaianDibatasiPadaPesertaDanSerahTerimaSelesai() {
        Pengguna asing = pengguna("Pengguna lain");
        assertThatThrownBy(() -> ratings.simpan(klaim.getId(), asing, 5, ""))
            .isInstanceOf(AccessDeniedException.class);
        klaim.setStatus(ClaimStatus.APPROVED);
        claims.saveAndFlush(klaim);
        assertThatThrownBy(() -> ratings.simpan(klaim.getId(), pemilik, 5, ""))
            .isInstanceOf(IllegalArgumentException.class);
        assertThat(ratings.ringkasan(penemu.getIdPengguna()).jumlah()).isZero();
    }

    @Test void satuPesertaHanyaDapatMenilaiSekaliDanSkorDibatasi() {
        assertThatThrownBy(() -> ratings.simpan(klaim.getId(), pemilik, 6, ""))
            .isInstanceOf(IllegalArgumentException.class);
        ratings.simpan(klaim.getId(), pemilik, 4, null);
        assertThatThrownBy(() -> ratings.simpan(klaim.getId(), pemilik, 5, "Ulang"))
            .isInstanceOf(IllegalArgumentException.class);
        assertThat(ratings.ringkasan(penemu.getIdPengguna()))
            .isEqualTo(new RatingService.Ringkasan(1, 4.0));
    }
}
