package com.lostfound.campus;

import com.lostfound.campus.model.*;
import com.lostfound.campus.repository.*;
import com.lostfound.campus.service.*;
import com.lostfound.campus.web.ReportForm;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.data.domain.PageRequest;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.ByteArrayOutputStream;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class CampusIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired PenggunaRepository users;
    @Autowired PelaporRepository reporters;
    @Autowired ReportRepository reports;
    @Autowired ReportPhotoRepository photos;
    @Autowired ClaimRepository claims;
    @Autowired MatchSuggestionRepository matches;
    @Autowired NotificationRepository notifications;
    @Autowired ActivityRepository activities;
    @Autowired MasterOptionRepository options;
    @Autowired PasswordEncoder encoder;
    @Autowired ReportService reportService;
    @Autowired ClaimService claimService;
    @Autowired RegistrationService registration;
    @Autowired MatchingService matching;
    @Autowired ReportSearch search;
    private Pengguna owner,finder,stranger,admin;
    @Test void percakapanTerbatasPadaPesertaSetelahPersetujuan() throws Exception {
        Claim c = claim();
        String detail = "/klaim/" + c.getId();
        String kirim = detail + "/pesan";
        mvc.perform(post(kirim).with(user(owner.getEmail())).with(csrf()).param("isi","Sebelum disetujui"))
            .andExpect(status().isBadRequest());
        claimService.act(c.getId(),"approve","","",admin);
        mvc.perform(post(kirim).with(user(stranger.getEmail())).with(csrf()).param("isi","Pesan luar"))
            .andExpect(status().isForbidden());
        mvc.perform(post(kirim).with(user(owner.getEmail())).with(csrf()).param("isi","Sampai di <lobi>"))
            .andExpect(redirectedUrl(detail+"#percakapan"));
        mvc.perform(get(detail).with(user(finder.getEmail()))).andExpect(content().string(containsString("Sampai di &lt;lobi&gt;")));
        mvc.perform(get(detail).with(user(admin.getEmail()).roles("ADMIN"))).andExpect(content().string(not(containsString("Sampai di"))));
        claimService.act(c.getId(),"complete","","Pemilik",admin);
        mvc.perform(post(kirim).with(user(finder.getEmail())).with(csrf()).param("isi","Sudah selesai"))
            .andExpect(status().isBadRequest());
    }
    private String hash;
    private Long category,location;

    @BeforeAll void password() { hash=encoder.encode("CampusPass123!"); }
    @BeforeEach void setup() {
        activities.deleteAll();notifications.deleteAll();matches.deleteAll();claims.deleteAll();
        photos.deleteAll();reports.deleteAll();reporters.deleteAll();users.deleteAll();users.flush();
        owner=account("owner");finder=account("finder");stranger=account("stranger");admin=account("admin");
        admin.setRole("admin");users.save(admin);
        category=options.findByKindAndActiveTrueOrderByName("CATEGORY").get(0).getId();
        location=options.findByKindAndActiveTrueOrderByName("LOCATION").get(0).getId();
    }
    private Pengguna account(String name) { return users.save(new Pengguna(name,name+"@campus.test",hash,"6281234567890")); }
    private ReportForm form(ReportKind kind) {
        var f=new ReportForm();f.setKind(kind);f.setTitle("Dompet kulit cokelat");f.setDescription("Dompet kulit cokelat dengan resleting dan tali pendek.");
        f.setCategoryId(category);f.setLocationId(location);f.setColor("Cokelat");f.setBrand("Campus");
        f.setOccurredAt(LocalDateTime.now(ZoneId.of("Asia/Jakarta")).minusDays(kind==ReportKind.LOST?2:1));
        f.setStorageNote("Pos utama");f.setSecretDetail("RAHASIA-KARTU-BIRU");return f;
    }
    private MockMultipartFile photo() throws Exception {
        var output=new ByteArrayOutputStream();ImageIO.write(new BufferedImage(30,20,BufferedImage.TYPE_INT_RGB),"png",output);
        return new MockMultipartFile("photos","foto.png","image/png",output.toByteArray());
    }
    private Report report(ReportKind kind,Pengguna user) throws Exception {
        return reportService.save(null,form(kind),kind==ReportKind.FOUND?List.of(photo()):List.of(),user);
    }
    private Claim claim() throws Exception {
        return claimService.submit(report(ReportKind.LOST,owner).getId(),report(ReportKind.FOUND,finder).getId(),
            "BUKTI-PEMILIK: Ada kartu akses biru dan uang pecahan sepuluh ribu.",owner);
    }
    @Test void publicPagesAndAccessBoundaries() throws Exception {
        for(String path:List.of("/","/login","/register","/assets/app.css"))
            mvc.perform(get(path)).andExpect(status().isOk());
        mvc.perform(get("/")).andExpect(content().string(not(containsString("/admin/master"))));
        mvc.perform(get("/lapor")).andExpect(status().is3xxRedirection()).andExpect(redirectedUrlPattern("**/login"));
        mvc.perform(get("/admin").with(user(owner.getEmail()).roles("PELAPOR"))).andExpect(status().isForbidden());
        mvc.perform(post("/lapor").with(user(owner.getEmail()))).andExpect(status().isForbidden());
        mvc.perform(post("/logout").with(user(owner.getEmail())).with(csrf())).andExpect(redirectedUrl("/login?logout"));
    }
    @Test @org.springframework.transaction.annotation.Transactional
    void unsRegistrationRequiresExactDomainAndActivatesAccount() {
        var unsRegistration=new RegistrationService(users,reporters,encoder,"student.uns.ac.id");
        assertThatThrownBy(()->unsRegistration.register("Test","test@student.uns.ac.id.evil.test","081234567890","mahasiswa","UNS001","Informatika","ValidPass123"))
            .isInstanceOf(IllegalArgumentException.class);
        unsRegistration.register("Test","TEST@STUDENT.UNS.AC.ID","081234567890","mahasiswa","UNS001","Informatika","ValidPass123");
        assertThat(users.findByEmailIgnoreCase("test@student.uns.ac.id").orElseThrow().getStatusAkun()).isEqualTo("aktif");
    }
    @Test void realLoginRejectsBadPasswordAndInactiveAccount() throws Exception {
        mvc.perform(post("/login").with(csrf()).param("email",owner.getEmail()).param("password","wrong"))
            .andExpect(redirectedUrl("/login?error"));
        mvc.perform(post("/login").with(csrf()).param("email"," OWNER@CAMPUS.TEST ").param("password","CampusPass123!"))
            .andExpect(redirectedUrl("/riwayat"));
        owner.setStatusAkun("nonaktif");users.save(owner);
        mvc.perform(post("/login").with(csrf()).param("email",owner.getEmail()).param("password","CampusPass123!"))
            .andExpect(redirectedUrl("/login?error"));
        mvc.perform(get("/riwayat").with(user(owner.getEmail()))).andExpect(redirectedUrl("/login?error"));
    }
    @Test void registrationPersistsAtomicallyAndNeverAcceptsRole() throws Exception {
        mvc.perform(post("/register").with(csrf()).param("fullName","Mahasiswa Baru").param("email","new@campus.test")
            .param("whatsapp","081234567890").param("reporterType","mahasiswa").param("studentNumber","NIM001").param("unit","Informatika")
            .param("password","SecurePass123").param("confirmPassword","SecurePass123").param("role","admin"))
            .andExpect(redirectedUrl("/login"));
        Pengguna saved=users.findByEmailIgnoreCase("new@campus.test").orElseThrow();
        assertThat(saved.getRole()).isEqualTo("pelapor");
        assertThat(saved.getNoWhatsapp()).isEqualTo("6281234567890");
        assertThat(encoder.matches("SecurePass123",saved.getPasswordHash())).isTrue();
        assertThat(reporters.existsByNomorInduk("NIM001")).isTrue();
        mvc.perform(post("/login").with(csrf()).param("email",saved.getEmail()).param("password","SecurePass123"))
            .andExpect(redirectedUrl("/riwayat"));
        long count=users.count();
        assertThatThrownBy(()->registration.register("Other","other@campus.test","081234567890","mahasiswa","NIM001","Unit","ValidPass123"))
            .isInstanceOf(IllegalArgumentException.class);
        assertThat(users.count()).isEqualTo(count);
        assertThatThrownBy(()->registration.register("Other","other@campus.test","081234567890","mahasiswa","NIM002","Unit","x1".repeat(40)))
            .isInstanceOf(IllegalArgumentException.class);
    }
    @Test void reportFormsStoreDataAndRenderAllMemberPages() throws Exception {
        mvc.perform(multipart("/lapor").file(photo()).with(user(finder.getEmail())).with(csrf())
            .param("kind","FOUND").param("title","Kunci motor hitam").param("description","Kunci motor dengan gantungan kulit berwarna hitam.")
            .param("categoryId",category.toString()).param("locationId",location.toString())
            .param("occurredAt","2026-01-01T10:00").param("storageNote","Pos keamanan"))
            .andExpect(status().is3xxRedirection());
        Report r=reports.findAll().get(0);
        mvc.perform(get("/")).andExpect(status().isOk()).andExpect(content().string(containsString("Kunci motor hitam")));
        for(String path:List.of("/lapor","/laporan/"+r.getId(),"/laporan/"+r.getId()+"/edit","/riwayat","/notifikasi"))
            mvc.perform(get(path).with(user(finder.getEmail()))).andExpect(status().isOk());
        mvc.perform(get("/foto/"+photos.idsForReport(r.getId()).get(0))).andExpect(status().isOk()).andExpect(content().contentType("image/jpeg"));
    }
    @Test void foundRequiresPhotoAndUploadsAreValidatedBeforeAnyWrite() throws Exception {
        assertThatThrownBy(()->reportService.save(null,form(ReportKind.FOUND),List.of(),finder)).isInstanceOf(IllegalArgumentException.class);
        var fake=new MockMultipartFile("photos","fake.png","image/png","<script>alert(1)</script>".getBytes());
        assertThatThrownBy(()->reportService.save(null,form(ReportKind.FOUND),List.of(fake),finder)).isInstanceOf(IllegalArgumentException.class);
        var large=new MockMultipartFile("photos","large.jpg","image/jpeg",new byte[2*1024*1024+1]);
        assertThatThrownBy(()->reportService.save(null,form(ReportKind.FOUND),List.of(large),finder)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(()->reportService.save(null,form(ReportKind.FOUND),List.of(photo(),photo(),photo(),photo()),finder)).isInstanceOf(IllegalArgumentException.class);
        ReportForm future=form(ReportKind.LOST);future.setOccurredAt(LocalDateTime.now(ZoneId.of("Asia/Jakarta")).plusDays(1));
        assertThatThrownBy(()->reportService.save(null,future,List.of(),owner)).isInstanceOf(IllegalArgumentException.class);
        assertThat(reports.count()).isZero();assertThat(photos.count()).isZero();
    }
    @Test void publicDetailHidesSecretsContactsAndEscapesText() throws Exception {
        ReportForm f=form(ReportKind.FOUND);f.setTitle("<script>alert('x')</script>");
        Report r=reportService.save(null,f,List.of(photo()),finder);
        mvc.perform(get("/laporan/"+r.getId())).andExpect(status().isOk())
            .andExpect(content().string(not(containsString("RAHASIA-KARTU-BIRU"))))
            .andExpect(content().string(not(containsString(finder.getEmail()))))
            .andExpect(content().string(not(containsString(finder.getNoWhatsapp()))))
            .andExpect(content().string(not(containsString("<script>alert"))))
            .andExpect(content().string(containsString("&lt;script&gt;")));
        mvc.perform(get("/laporan/"+r.getId()).with(user(finder.getEmail()))).andExpect(content().string(containsString("RAHASIA-KARTU-BIRU")));
        mvc.perform(get("/laporan/"+r.getId()+"/edit").with(user(stranger.getEmail()))).andExpect(status().isForbidden());
        assertThatThrownBy(()->reportService.cancel(r.getId(),stranger)).isInstanceOf(AccessDeniedException.class);
    }
    @Test void editingEnforcesOwnershipVersionAndClaimLocks() throws Exception {
        Report r=report(ReportKind.LOST,owner);
        ReportForm edit=reportService.form(r);edit.setTitle("Judul baru");
        reportService.save(r.getId(),edit,List.of(),owner);
        assertThatThrownBy(()->reportService.save(r.getId(),edit,List.of(),owner)).isInstanceOf(IllegalArgumentException.class);
        Report found=report(ReportKind.FOUND,finder);
        claimService.submit(r.getId(),found.getId(),"Bukti yang sangat lengkap dengan ciri khusus kepemilikan.",owner);
        assertThatThrownBy(()->reportService.cancel(r.getId(),owner)).isInstanceOf(IllegalArgumentException.class);
        var fresh=reportService.form(reportService.get(r.getId()));
        assertThatThrownBy(()->reportService.save(r.getId(),fresh,List.of(),owner)).isInstanceOf(IllegalArgumentException.class);
    }
    @Test void fullClaimLifecycleProtectsEvidenceAndSynchronizesBothReports() throws Exception {
        Claim c=claim();
        mvc.perform(get("/klaim/"+c.getId()).with(user(stranger.getEmail()))).andExpect(status().isForbidden());
        mvc.perform(get("/klaim/"+c.getId()).with(user(owner.getEmail()))).andExpect(status().isOk())
            .andExpect(content().string(containsString("BUKTI-PEMILIK")))
            .andExpect(content().string(not(containsString("RAHASIA-KARTU-BIRU"))))
            .andExpect(content().string(not(containsString(finder.getEmail()))));
        mvc.perform(get("/klaim/"+c.getId()).with(user(finder.getEmail()))).andExpect(status().isOk())
            .andExpect(content().string(not(containsString("BUKTI-PEMILIK"))));
        assertThatThrownBy(()->claimService.act(c.getId(),"approve","","",owner)).isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(()->claimService.act(c.getId(),"complete","","Penerima",admin)).isInstanceOf(IllegalArgumentException.class);
        mvc.perform(post("/admin/klaim/"+c.getId()+"/approve").with(user(admin.getEmail()).roles("ADMIN")).with(csrf()).param("note","Bukti sesuai"))
            .andExpect(redirectedUrl("/klaim/"+c.getId()));
        mvc.perform(get("/klaim/"+c.getId()).with(user(owner.getEmail()))).andExpect(content().string(containsString(finder.getEmail())));
        assertThatThrownBy(()->claimService.act(c.getId(),"complete","","",admin)).isInstanceOf(IllegalArgumentException.class);
        claimService.act(c.getId(),"complete","","Nama Penerima",admin);
        assertThat(claimService.get(c.getId()).getStatus()).isEqualTo(ClaimStatus.COMPLETED);
        mvc.perform(post("/klaim/"+c.getId()+"/rating").with(user(finder.getEmail())).with(csrf()).param("skor","5").param("ulasan","Pemilik tepat waktu"))
            .andExpect(redirectedUrl("/klaim/"+c.getId()));
        mvc.perform(post("/klaim/"+c.getId()+"/rating").with(user(owner.getEmail())).with(csrf()).param("skor","6")).andExpect(status().isBadRequest());
        mvc.perform(post("/klaim/"+c.getId()+"/rating").with(user(owner.getEmail())).with(csrf()).param("skor","5").param("ulasan","Pelayanan cepat")).andExpect(redirectedUrl("/klaim/"+c.getId()));
        mvc.perform(post("/klaim/"+c.getId()+"/rating").with(user(owner.getEmail())).with(csrf()).param("skor","4")).andExpect(status().isBadRequest());
        mvc.perform(get("/klaim/"+c.getId()).with(user(owner.getEmail()))).andExpect(content().string(containsString("Pelayanan cepat")));
        assertThat(reportService.get(c.getLost().getId()).getStatus()).isEqualTo(ReportStatus.COMPLETED);
        assertThat(reportService.get(c.getFound().getId()).getStatus()).isEqualTo(ReportStatus.COMPLETED);
        assertThat(search.search("",null,null,null,null,null,null,null,false,0,"newest").getTotalElements()).isZero();
        mvc.perform(get("/laporan/"+c.getFound().getId())).andExpect(status().isNotFound());
        mvc.perform(get("/foto/"+photos.idsForReport(c.getFound().getId()).get(0))).andExpect(status().isNotFound());
        assertThat(notifications.countByUserIdPenggunaAndReadFalse(owner.getIdPengguna())).isGreaterThan(0);
    }
    @Test void rejectAndWithdrawReleaseReportsButBlockDuplicatePair() throws Exception {
        Claim c=claim();
        assertThatThrownBy(()->claimService.act(c.getId(),"reject","","",admin)).isInstanceOf(IllegalArgumentException.class);
        claimService.act(c.getId(),"reject","Ciri tidak sesuai","",admin);
        assertThat(reportService.get(c.getFound().getId()).isOpen()).isTrue();
        assertThat(reportService.get(c.getLost().getId()).isOpen()).isTrue();
        assertThatThrownBy(()->claimService.submit(c.getLost().getId(),c.getFound().getId(),"Bukti tambahan yang panjang dan jelas untuk verifikasi.",owner)).isInstanceOf(IllegalArgumentException.class);
        Claim second=claimService.submit(report(ReportKind.LOST,stranger).getId(),c.getFound().getId(),"Bukti lain yang panjang dan jelas untuk pemeriksaan.",stranger);
        claimService.act(second.getId(),"cancel","","",stranger);
        assertThat(claimService.get(second.getId()).getStatus()).isEqualTo(ClaimStatus.CANCELLED);
        assertThat(reportService.get(c.getFound().getId()).isOpen()).isTrue();
    }
    @Test void concurrentClaimsHaveExactlyOneWinner() throws Exception {
        Report lostA=report(ReportKind.LOST,owner),lostB=report(ReportKind.LOST,stranger),found=report(ReportKind.FOUND,finder);
        var start=new CountDownLatch(1);var pool=Executors.newFixedThreadPool(2);
        try {
            Callable<Boolean> a=()->{start.await();try { claimService.submit(lostA.getId(),found.getId(),"Bukti A yang panjang dan cukup untuk klaim kepemilikan.",owner);return true;}catch(IllegalArgumentException ex){return false;}};
            Callable<Boolean> b=()->{start.await();try { claimService.submit(lostB.getId(),found.getId(),"Bukti B yang panjang dan cukup untuk klaim kepemilikan.",stranger);return true;}catch(IllegalArgumentException ex){return false;}};
            var one=pool.submit(a);var two=pool.submit(b);start.countDown();
            assertThat(List.of(one.get(15,TimeUnit.SECONDS),two.get(15,TimeUnit.SECONDS))).containsExactlyInAnyOrder(true,false);
            assertThat(claims.count()).isEqualTo(1);
        } finally { pool.shutdownNow(); }
    }
    @Test void matchingRespectsChronologyAndOwnership() throws Exception {
        Report lost=report(ReportKind.LOST,owner),found=report(ReportKind.FOUND,finder);
        assertThat(matches.forReport(lost.getId(),PageRequest.of(0,10))).hasSize(1);
        assertThat(matching.score(lost,found).value()).isEqualTo(6);
        found.setOccurredAt(lost.getOccurredAt().minusHours(1));
        assertThat(matching.score(lost,found).value()).isZero();
        found.setOccurredAt(lost.getOccurredAt().plusHours(1));found.setOwner(owner);
        assertThat(matching.score(lost,found).value()).isZero();
    }
    @Test void filtersAndPaginationAreRealAndKeepClosedReportsPrivate() throws Exception {
        report(ReportKind.LOST,owner);Report found=report(ReportKind.FOUND,finder);
        assertThat(search.search("resleting",ReportKind.FOUND,category,location,null,null,null,null,false,0,"newest").getTotalElements()).isEqualTo(1);
        assertThat(search.search("tidakada",null,null,null,null,null,null,null,false,0,"newest").isEmpty()).isTrue();
        assertThat(search.search("%",null,null,null,null,null,null,null,false,0,"newest").isEmpty()).isTrue();
        reportService.cancel(found.getId(),finder);
        assertThat(search.search("",ReportKind.FOUND,null,null,null,null,null,null,false,0,"newest").isEmpty()).isTrue();
        mvc.perform(get("/laporan/"+found.getId()).with(user(finder.getEmail()))).andExpect(status().isOk());
        for(int i=0;i<12;i++) report(ReportKind.LOST,owner);
        var first=search.search("",null,null,null,null,null,null,null,false,0,"newest");
        assertThat(first.getContent()).hasSize(12);assertThat(first.hasNext()).isTrue();
        mvc.perform(get("/").param("q","Dompet").param("page","1")).andExpect(status().isOk());
    }
    @Test void adminPagesAndNotificationsRenderAndAreScoped() throws Exception {
        Claim c=claim();
        for(String path:List.of("/admin","/admin/master","/admin/pengguna","/admin/laporan","/admin/aktivitas","/klaim/"+c.getId()))
            mvc.perform(get(path).with(user(admin.getEmail()).roles("ADMIN"))).andExpect(status().isOk());
        long finderUnread=notifications.countByUserIdPenggunaAndReadFalse(finder.getIdPengguna());
        mvc.perform(post("/notifikasi/read").with(user(owner.getEmail())).with(csrf())).andExpect(redirectedUrl("/notifikasi"));
        assertThat(notifications.countByUserIdPenggunaAndReadFalse(owner.getIdPengguna())).isZero();
        assertThat(notifications.countByUserIdPenggunaAndReadFalse(finder.getIdPengguna())).isEqualTo(finderUnread);
        mvc.perform(get("/notifikasi").with(user(owner.getEmail()))).andExpect(status().isOk());
        mvc.perform(post("/admin/pengguna/"+finder.getIdPengguna()+"/status").with(user(admin.getEmail()).roles("ADMIN")).with(csrf()).param("active","false")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/riwayat").with(user(finder.getEmail()))).andExpect(redirectedUrl("/login?error"));
    }
}
