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
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.Set;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final Accounts accounts;private final ClaimService service;private final ClaimRepository claims;
    private final MasterOptionRepository options;private final PenggunaRepository users;private final ActivityRepository activities;
    private final ReportSearch search;private final ReportController reportViews;private final Events events;private final PelaporRepository reporters;
    public AdminController(Accounts accounts,ClaimService service,ClaimRepository claims,MasterOptionRepository options,
                           PenggunaRepository users,ActivityRepository activities,ReportSearch search,ReportController reportViews,Events events,PelaporRepository reporters) {
        this.accounts=accounts;this.service=service;this.claims=claims;this.options=options;this.users=users;
        this.activities=activities;this.search=search;this.reportViews=reportViews;this.events=events;this.reporters=reporters;
    }
    @GetMapping public String dashboard(@RequestParam(defaultValue="PENDING") ClaimStatus status,@RequestParam(defaultValue="0") int page,Model model) {
        model.addAttribute("claims",claims.findByStatus(status,PageRequest.of(Math.max(0,page),20,Sort.by("createdAt"))));
        model.addAttribute("selectedStatus",status);model.addAttribute("statuses",ClaimStatus.values());
        model.addAttribute("pending",claims.countByStatus(ClaimStatus.PENDING));model.addAttribute("approved",claims.countByStatus(ClaimStatus.APPROVED));
        model.addAttribute("completed",claims.countByStatus(ClaimStatus.COMPLETED));return "admin";
    }
    @PostMapping("/klaim/{id}/{action}") public String act(@PathVariable Long id,@PathVariable String action,
                                                          @RequestParam(defaultValue="") String note,@RequestParam(defaultValue="") String recipient,
                                                          Authentication auth,RedirectAttributes redirect) {
        service.act(id,action,note,recipient,accounts.require(auth));
        redirect.addFlashAttribute("successMessage","Status klaim diperbarui.");return "redirect:/klaim/"+id;
    }
    @GetMapping("/master") public String master(Model model) { model.addAttribute("options",options.findAllByOrderByKindAscNameAsc());return "master"; }
    @PostMapping("/master") @Transactional public String saveOption(@RequestParam(required=false) Long id,@RequestParam String kind,
                                                                    @RequestParam String name,@RequestParam(defaultValue="false") boolean active,
                                                                    Authentication auth) {
        var admin=accounts.require(auth);accounts.admin(admin);
        if(!Set.of("CATEGORY","LOCATION").contains(kind) || name.isBlank() || name.strip().length()>100)
            throw new IllegalArgumentException("Pilih tipe data dan isi nama maksimal 100 karakter.");
        MasterOption option=id==null?new MasterOption():options.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
        if(id!=null && !kind.equals(option.getKind()))throw new IllegalArgumentException("Tipe data tidak dapat diubah.");
        option.setKind(kind);option.setName(name.strip());option.setActive(active);options.save(option);
        events.log(admin,"Memperbarui kategori/lokasi","/admin/master");return "redirect:/admin/master";
    }
    @GetMapping("/pengguna") public String users(@RequestParam(defaultValue="0") int page,Model model) {
        var result=users.findAll(PageRequest.of(Math.max(0,page),20,Sort.by("idPengguna").descending()));
        model.addAttribute("users",result);
        var profiles=new java.util.HashMap<Long,Pelapor>();
        reporters.findAllById(result.map(Pengguna::getIdPengguna).toList()).forEach(p->profiles.put(p.getIdPengguna(),p));
        model.addAttribute("profiles",profiles);return "pengguna";
    }
    @PostMapping("/pengguna/{id}/status") @Transactional public String status(@PathVariable Long id,@RequestParam boolean active,Authentication auth) {
        var admin=accounts.require(auth);accounts.admin(admin);
        var user=users.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
        if(user.isAdmin())throw new IllegalArgumentException("Status akun petugas tidak dapat diubah melalui halaman ini.");
        user.setStatusAkun(active?"aktif":"nonaktif");events.log(admin,active?"Mengaktifkan akun":"Menonaktifkan akun","/admin/pengguna");return "redirect:/admin/pengguna";
    }
    @GetMapping("/laporan") public String reports(@RequestParam(defaultValue="") String q,@RequestParam(defaultValue="0") int page,Model model) {
        reportViews.cards(search.search(q,null,null,null,null,null,null,null,true,page,"newest"),model);model.addAttribute("q",q);return "admin-laporan";
    }
    @GetMapping("/aktivitas") public String activity(@RequestParam(defaultValue="0") int page,Model model) {
        model.addAttribute("activities",activities.findAllByOrderByCreatedAtDesc(PageRequest.of(Math.max(0,page),30)));return "aktivitas";
    }
}
