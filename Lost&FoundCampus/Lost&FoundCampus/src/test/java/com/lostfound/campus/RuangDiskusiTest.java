package com.lostfound.campus;

import com.lostfound.campus.model.*;
import com.lostfound.campus.repository.*;
import com.lostfound.campus.service.*;
import com.lostfound.campus.web.ReportForm;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.assertj.core.api.Assertions.*;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RuangDiskusiTest {
    @Autowired RuangDiskusi diskusi;
    @Autowired ReportService laporan;
    @Autowired ClaimService klaim;
    @Autowired PenggunaRepository users;
    @Autowired MasterOptionRepository options;
    @Autowired JdbcTemplate db;
    @Autowired MockMvc mvc;
    Pengguna pemilik,penemu,orangLain,admin;
    Report hilang,temuan;
    long ruang;

    @BeforeEach void setup() throws Exception {
        for (String table:List.of("pesan_diskusi","ruang_diskusi","pesan_klaim","rating","activity",
                "notification","match_suggestion","claim","report_photo","report","pelapor","pengguna"))
            db.update("DELETE FROM "+table);
        pemilik=akun("pemilik");penemu=akun("penemu");orangLain=akun("lain");admin=akun("admin");
        admin.setRole("admin");users.save(admin);
        hilang=lapor(ReportKind.LOST,pemilik);
        temuan=lapor(ReportKind.FOUND,penemu);
        ruang=diskusi.buka(hilang.getId(),temuan.getId(),pemilik);
    }
    Pengguna akun(String nama) { return users.save(new Pengguna(nama,nama+"@campus.test","unused","6281234567890")); }
    Report lapor(ReportKind kind,Pengguna user) throws Exception {
        var f=new ReportForm();f.setKind(kind);f.setTitle("Dompet cokelat");f.setDescription("Dompet cokelat dengan resleting.");
        f.setCategoryId(options.findByKindAndActiveTrueOrderByName("CATEGORY").get(0).getId());
        f.setLocationId(options.findByKindAndActiveTrueOrderByName("LOCATION").get(0).getId());
        f.setOccurredAt(LocalDateTime.now(ZoneId.of("Asia/Jakarta")).minusDays(kind==ReportKind.LOST?2:1));
        f.setStorageNote("Pos keamanan");f.setSecretDetail("Ciri rahasia");
        var out=new ByteArrayOutputStream();ImageIO.write(new BufferedImage(20,20,BufferedImage.TYPE_INT_RGB),"png",out);
        var photo=new MockMultipartFile("photos","foto.png","image/png",out.toByteArray());
        return laporan.save(null,f,kind==ReportKind.FOUND?List.of(photo):List.of(),user);
    }
    String token() { return UUID.randomUUID().toString(); }
    Claim klaimPasangan() { return klaim.submit(hilang.getId(),temuan.getId(),"Ada tanda khusus dan kartu pribadi di dalam dompet.",pemilik); }

    @Test void diskusiSebelumKlaimTerbatasPadaDuaPelaporDanTeksDiEscape() throws Exception {
        assertThat(db.queryForObject("SELECT COUNT(*) FROM claim",Integer.class)).isZero();
        assertThat(diskusi.lihat(ruang,pemilik).dapatMengirim()).isTrue();
        assertThat(diskusi.buka(hilang.getId(),temuan.getId(),penemu)).isEqualTo(ruang);
        assertThat(diskusi.daftar(orangLain,0)).isEmpty();
        assertThatThrownBy(()->diskusi.buka(temuan.getId(),hilang.getId(),pemilik)).isInstanceOf(AccessDeniedException.class);
        for (Pengguna luar:List.of(orangLain,admin)) {
            assertThatThrownBy(()->diskusi.buka(hilang.getId(),temuan.getId(),luar)).isInstanceOf(AccessDeniedException.class);
            assertThatThrownBy(()->diskusi.baca(ruang,luar,null)).isInstanceOf(AccessDeniedException.class);
            assertThatThrownBy(()->diskusi.kirim(ruang,luar,"Saya",token())).isInstanceOf(AccessDeniedException.class);
            mvc.perform(get("/diskusi/"+ruang).with(user(luar.getEmail()))).andExpect(status().isForbidden());
        }
        mvc.perform(post("/diskusi/"+ruang+"/pesan").with(user(pemilik.getEmail()))
            .param("isi","Tes CSRF").param("requestId",token())).andExpect(status().isForbidden());
        mvc.perform(post("/diskusi/"+ruang+"/pesan").with(user(pemilik.getEmail())).with(csrf())
            .param("isi","Ciri <rahasia>").param("requestId",token())).andExpect(status().is3xxRedirection());
        mvc.perform(get("/diskusi/"+ruang).with(user(penemu.getEmail()))).andExpect(status().isOk())
            .andExpect(content().string(containsString("Ciri &lt;rahasia&gt;")));
        mvc.perform(get("/diskusi").with(user(pemilik.getEmail()))).andExpect(status().isOk());
        mvc.perform(get("/diskusi").with(user(orangLain.getEmail())))
            .andExpect(content().string(not(containsString("Dompet cokelat"))));
        assertThatThrownBy(()->diskusi.kirim(ruang,pemilik," ",token())).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(()->diskusi.kirim(ruang,pemilik,"x".repeat(1001),token())).isInstanceOf(IllegalArgumentException.class);
    }

    @Test void pengirimanUlangSerentakHanyaMencatatSatuPesanDanNotifikasi() throws Exception {
        long sebelum=db.queryForObject("SELECT COUNT(*) FROM notification",Long.class);
        var mulai=new CountDownLatch(1);var pool=Executors.newFixedThreadPool(2);String requestId=token();
        Callable<Void> kirim=()->{mulai.await();diskusi.kirim(ruang,pemilik,"Apa warna bagian dalam?",requestId);return null;};
        try {
            var satu=pool.submit(kirim);var dua=pool.submit(kirim);mulai.countDown();
            satu.get(15,TimeUnit.SECONDS);dua.get(15,TimeUnit.SECONDS);
        } finally { pool.shutdownNow(); }
        assertThat(diskusi.baca(ruang,penemu,null).daftar()).hasSize(1);
        assertThat(db.queryForObject("SELECT COUNT(*) FROM notification",Long.class)).isEqualTo(sebelum+1);
        assertThatThrownBy(()->diskusi.kirim(ruang,pemilik,"Pesan lain",requestId)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test void perhitunganUlangDanPembukaanSerentakMenjagaRuangSertaPesan() throws Exception {
        diskusi.kirim(ruang,penemu,"Ada kartu di dalam.",token());
        ReportForm edit=laporan.form(laporan.get(hilang.getId()));edit.setDescription("Dompet cokelat memiliki resleting.");
        laporan.save(hilang.getId(),edit,List.of(),pemilik);
        assertThat(diskusi.buka(hilang.getId(),temuan.getId(),pemilik)).isEqualTo(ruang);
        assertThat(diskusi.baca(ruang,pemilik,null).daftar()).hasSize(1);
        db.update("DELETE FROM ruang_diskusi WHERE id=?",ruang);
        var mulai=new CountDownLatch(1);var pool=Executors.newFixedThreadPool(2);
        Callable<Long> buka=()->{mulai.await();return diskusi.buka(hilang.getId(),temuan.getId(),pemilik);};
        try {
            var satu=pool.submit(buka);var dua=pool.submit(buka);mulai.countDown();
            assertThat(satu.get(15,TimeUnit.SECONDS)).isEqualTo(dua.get(15,TimeUnit.SECONDS));
        } finally { pool.shutdownNow(); }
        assertThat(db.queryForObject("SELECT COUNT(*) FROM ruang_diskusi WHERE lost_id=? AND found_id=?",Integer.class,
            hilang.getId(),temuan.getId())).isEqualTo(1);
    }

    @Test void klaimPasanganLainMembuatDiskusiLamaHanyaBaca() throws Exception {
        Report hilangLain=lapor(ReportKind.LOST,orangLain);
        diskusi.kirim(ruang,pemilik,"Riwayat lama",token());
        klaim.submit(hilangLain.getId(),temuan.getId(),"Ciri kepemilikan dari pengaju lain sangat lengkap.",orangLain);
        assertThat(diskusi.lihat(ruang,pemilik).dapatMengirim()).isFalse();
        assertThatThrownBy(()->diskusi.kirim(ruang,pemilik,"Lanjutan",token())).isInstanceOf(IllegalArgumentException.class);
        assertThat(diskusi.baca(ruang,pemilik,null).daftar()).hasSize(1);
    }

    @Test void klaimDitolakTetapMenyimpanRiwayat() {
        diskusi.kirim(ruang,penemu,"Riwayat sebelum keputusan",token());
        Claim c=klaimPasangan();klaim.act(c.getId(),"reject","Bukti tidak sesuai","",admin);
        assertThat(diskusi.lihat(ruang,pemilik).dapatMengirim()).isFalse();
        assertThatThrownBy(()->diskusi.kirim(ruang,pemilik,"Lagi",token())).isInstanceOf(IllegalArgumentException.class);
        assertThat(diskusi.baca(ruang,penemu,null).daftar()).hasSize(1);
    }

    @Test void klaimSelesaiHanyaBaca() {
        Claim c=klaimPasangan();
        diskusi.kirim(ruang,pemilik,"Sedang menunggu verifikasi.",token());
        klaim.act(c.getId(),"approve","","",admin);
        diskusi.kirim(ruang,penemu,"Bertemu di pos keamanan.",token());
        klaim.act(c.getId(),"complete","","Pemilik",admin);
        assertThat(diskusi.lihat(ruang,pemilik).dapatMengirim()).isFalse();
        assertThat(diskusi.baca(ruang,penemu,null).daftar()).hasSize(2);
        assertThatThrownBy(()->diskusi.kirim(ruang,pemilik,"Lagi",token())).isInstanceOf(IllegalArgumentException.class);
    }

    @Test void klaimDibatalkanDanLaporanDibatalkanMenutupPengiriman() {
        Claim c=klaimPasangan();klaim.act(c.getId(),"cancel","","",pemilik);
        assertThat(diskusi.lihat(ruang,pemilik).dapatMengirim()).isFalse();
        assertThatThrownBy(()->diskusi.kirim(ruang,pemilik,"Lagi",token())).isInstanceOf(IllegalArgumentException.class);
        laporan.cancel(hilang.getId(),pemilik);
        assertThat(diskusi.lihat(ruang,penemu).dapatMengirim()).isFalse();
    }

    @Test void pembatalanLaporanSebelumKlaimMenutupPengiriman() {
        diskusi.kirim(ruang,pemilik,"Pertanyaan awal",token());
        laporan.cancel(hilang.getId(),pemilik);
        assertThat(diskusi.lihat(ruang,penemu).dapatMengirim()).isFalse();
        assertThatThrownBy(()->diskusi.kirim(ruang,penemu,"Jawaban",token())).isInstanceOf(IllegalArgumentException.class);
        assertThat(diskusi.baca(ruang,pemilik,null).daftar()).hasSize(1);
    }
}

