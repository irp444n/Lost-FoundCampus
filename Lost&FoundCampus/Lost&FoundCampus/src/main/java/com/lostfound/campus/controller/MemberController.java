package com.lostfound.campus.controller;
import com.lostfound.campus.model.*;
import com.lostfound.campus.repository.*;
import com.lostfound.campus.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.data.domain.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;

@Controller
public class MemberController {
    private final Accounts accounts;private final ReportSearch search;private final ReportController reportViews;
    private final RatingService ratings;
    private final PercakapanKlaim percakapan;
    private final ClaimRepository claims;private final ClaimService claimService;private final NotificationRepository notifications;
    public MemberController(Accounts accounts,ReportSearch search,ReportController reportViews,ClaimRepository claims,
                            ClaimService claimService,NotificationRepository notifications,RatingService ratings,
                            PercakapanKlaim percakapan) {
        this.percakapan=percakapan;
        this.ratings=ratings;
        this.accounts=accounts;this.search=search;this.reportViews=reportViews;this.claims=claims;this.claimService=claimService;this.notifications=notifications;
    }
    @GetMapping("/riwayat") public String history(Authentication auth,@RequestParam(defaultValue="0") int page,
                                                 @RequestParam(defaultValue="0") int claimPage,Model model) {
        Pengguna user=accounts.require(auth);
        reportViews.cards(search.search("",null,null,null,null,null,null,user.getIdPengguna(),true,page,"newest"),model);
        model.addAttribute("claims",claims.forUser(user.getIdPengguna(),PageRequest.of(Math.max(0,claimPage),10,Sort.by("createdAt").descending())));
        return "riwayat";
    }
    @PostMapping("/klaim") public String submit(@RequestParam Long lostId,@RequestParam Long foundId,@RequestParam String evidence,
                                                Authentication auth,RedirectAttributes redirect) {
        try {
            Claim c=claimService.submit(lostId,foundId,evidence,accounts.require(auth));
            redirect.addFlashAttribute("successMessage","Klaim terkirim. Petugas akan memeriksa bukti kepemilikan.");
            return "redirect:/klaim/"+c.getId();
        } catch(IllegalArgumentException ex) {
            redirect.addFlashAttribute("errorMessage",ex.getMessage());redirect.addFlashAttribute("evidence",evidence);
            return "redirect:/laporan/"+foundId;
        }
    }
    @GetMapping("/klaim/{id}") public String claim(@PathVariable Long id,@RequestParam(required=false) Long sebelum,Authentication auth,Model model) {
        Pengguna user=accounts.require(auth);Claim c=claimService.get(id);claimService.requireVisible(c,user);
        model.addAttribute("claim",c);
        if (percakapan.dapatMembaca(c,user)) model.addAttribute("percakapan",percakapan.baca(c,user,sebelum));
        model.addAttribute("ratingLayanan",ratings.lihat(id).orElse(null));
        model.addAttribute("ratingSaya",ratings.lihatDari(id,user.getIdPengguna()).orElse(null));
        model.addAttribute("pasanganPenilaian",ratings.pasangan(c,user).orElse(null));
        model.addAttribute("ratingDariPasangan",ratings.pasangan(c,user)
            .flatMap(p -> ratings.lihatDari(id,p.getIdPengguna())).orElse(null));
        model.addAttribute("reputasiPemilik",ratings.ringkasan(c.getLost().getOwner().getIdPengguna()));
        model.addAttribute("reputasiPenemu",ratings.ringkasan(c.getFound().getOwner().getIdPengguna()));
        model.addAttribute("claimant",c.getLost().getOwner().getIdPengguna().equals(user.getIdPengguna()));
        model.addAttribute("showContacts",user.isAdmin() || c.getStatus()==ClaimStatus.APPROVED || c.getStatus()==ClaimStatus.COMPLETED);
        return "klaim";
    }
    @PostMapping("/klaim/{id}/pesan")
    public String kirimPesan(@PathVariable long id, @RequestParam String isi, Authentication auth) {
        percakapan.kirim(id, accounts.require(auth), isi);
        return "redirect:/klaim/" + id + "#percakapan";
    }
    @PostMapping("/klaim/{id}/rating")
    public String rate(@PathVariable Long id,@RequestParam int skor,@RequestParam(defaultValue="") String ulasan,
                       Authentication auth,RedirectAttributes redirect) {
        ratings.simpan(id,accounts.require(auth),skor,ulasan);
        redirect.addFlashAttribute("successMessage","Penilaian tersimpan. Terima kasih!");
        return "redirect:/klaim/"+id;
    }
    @PostMapping("/klaim/{id}/cancel") public String cancel(@PathVariable Long id,Authentication auth,RedirectAttributes redirect) {
        claimService.act(id,"cancel","","",accounts.require(auth));redirect.addFlashAttribute("successMessage","Klaim dibatalkan.");return "redirect:/klaim/"+id;
    }
    @GetMapping("/notifikasi") public String notifications(Authentication auth,@RequestParam(defaultValue="0") int page,Model model) {
        model.addAttribute("notifications",notifications.findByUserIdPenggunaOrderByCreatedAtDesc(accounts.require(auth).getIdPengguna(),PageRequest.of(Math.max(0,page),20)));
        return "notifikasi";
    }
    @PostMapping("/notifikasi/read") @Transactional public String read(Authentication auth) {
        notifications.markAllRead(accounts.require(auth).getIdPengguna());return "redirect:/notifikasi";
    }
}
