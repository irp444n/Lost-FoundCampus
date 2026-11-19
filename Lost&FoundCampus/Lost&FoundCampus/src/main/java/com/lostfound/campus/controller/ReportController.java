package com.lostfound.campus.controller;
import com.lostfound.campus.model.*;
import com.lostfound.campus.repository.*;
import com.lostfound.campus.service.*;
import com.lostfound.campus.web.ReportForm;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.data.domain.*;
import java.time.*;
import java.util.*;

@Controller
public class ReportController {
    private final ReportService service; private final ReportSearch search; private final Accounts accounts;
    private final RatingService ratings;
    private final ReportRepository reports; private final ReportPhotoRepository photos; private final MatchSuggestionRepository matches;
    public ReportController(ReportService service,ReportSearch search,Accounts accounts,ReportRepository reports,
                            ReportPhotoRepository photos,MatchSuggestionRepository matches,RatingService ratings) {
        this.ratings=ratings;
        this.service=service;this.search=search;this.accounts=accounts;this.reports=reports;this.photos=photos;this.matches=matches;
    }
    @GetMapping("/")
    public String index(@RequestParam(defaultValue="") String q,@RequestParam(required=false) ReportKind kind,
                        @RequestParam(required=false) Long category,@RequestParam(required=false) Long location,
                        @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,
                        @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to,
                        @RequestParam(required=false) ReportStatus status,@RequestParam(defaultValue="0") int page,
                        @RequestParam(defaultValue="newest") String order,Model model) {
        Page<Report> result=search.search(q,kind,category,location,from,to,status,null,false,page,order);
        cards(result,model);
        model.addAttribute("q",q);model.addAttribute("kind",kind);model.addAttribute("category",category);
        model.addAttribute("location",location);model.addAttribute("from",from);model.addAttribute("to",to);
        model.addAttribute("selectedStatus",status);model.addAttribute("order",order);
        model.addAttribute("lostCount",reports.countByKindAndStatus(ReportKind.LOST,ReportStatus.OPEN));
        model.addAttribute("foundCount",reports.countByKindAndStatus(ReportKind.FOUND,ReportStatus.OPEN));
        model.addAttribute("returnedCount",reports.countByKindAndStatus(ReportKind.FOUND,ReportStatus.COMPLETED));
        return "index";
    }
    public void cards(Page<Report> result,Model model) {
        model.addAttribute("reports",result);
        Map<Long,Long> covers=new HashMap<>();
        for (Report r:result) { var ids=photos.idsForReport(r.getId());if(!ids.isEmpty()) covers.put(r.getId(),ids.get(0)); }
        model.addAttribute("covers",covers);
    }
    @GetMapping("/laporan/{id}") public String detail(@PathVariable Long id,Authentication auth,Model model) {
        Report r=service.get(id);Pengguna user=accounts.optional(auth);service.requireVisible(r,user);
        model.addAttribute("report",r);model.addAttribute("photoIds",photos.idsForReport(id));
        model.addAttribute("reputasiPelapor",ratings.ringkasan(r.getOwner().getIdPengguna()));
        boolean manager=service.manages(r,user);model.addAttribute("manager",manager);
        model.addAttribute("suggestions",manager?matches.forReport(id,PageRequest.of(0,10)):List.of());
        model.addAttribute("myLost",user!=null && !user.isAdmin() && r.getKind()==ReportKind.FOUND && r.isOpen() && !service.owns(r,user)
            ?reports.findByOwnerIdPenggunaAndKindAndStatusOrderByCreatedAtDesc(user.getIdPengguna(),ReportKind.LOST,ReportStatus.OPEN):List.of());
        return "detail";
    }
    @GetMapping("/lapor") public String create(@RequestParam(required=false) ReportKind kind,Model model) {
        ReportForm f=new ReportForm();if(kind!=null)f.setKind(kind);
        model.addAttribute("form",f);return "lapor";
    }
    @GetMapping("/laporan/{id}/edit") public String edit(@PathVariable Long id,Authentication auth,Model model) {
        Report r=service.get(id);if(!service.manages(r,accounts.require(auth)))throw new AccessDeniedException("Laporan ini bukan milik Anda.");
        if(!r.isOpen())throw new IllegalArgumentException("Laporan sedang diproses atau sudah ditutup.");
        model.addAttribute("form",service.form(r));model.addAttribute("editId",id);return "lapor";
    }
    @PostMapping({"/lapor","/laporan/{id}/edit"})
    public String save(@PathVariable(required=false) Long id,@Valid @ModelAttribute("form") ReportForm form,BindingResult errors,
                       @RequestParam(required=false) List<MultipartFile> photos,Authentication auth,Model model,RedirectAttributes redirect) {
        model.addAttribute("editId",id);
        if(errors.hasErrors())return "lapor";
        try {
            Report r=service.save(id,form,photos,accounts.require(auth));
            redirect.addFlashAttribute("successMessage",id==null?"Laporan berhasil diterbitkan.":"Laporan berhasil diperbarui.");
            return "redirect:/laporan/"+r.getId();
        } catch(IllegalArgumentException ex) { model.addAttribute("errorMessage",ex.getMessage());return "lapor"; }
    }
    @PostMapping("/laporan/{id}/cancel") public String cancel(@PathVariable Long id,Authentication auth,RedirectAttributes redirect) {
        service.cancel(id,accounts.require(auth));redirect.addFlashAttribute("successMessage","Laporan dibatalkan dan tersimpan di riwayat.");return "redirect:/riwayat";
    }
    @GetMapping("/foto/{id}") public ResponseEntity<byte[]> photo(@PathVariable Long id,Authentication auth) {
        var photo=photos.findById(id).orElseThrow(()->new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND));
        service.requireVisible(photo.getReport(),accounts.optional(auth));
        return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).cacheControl(CacheControl.noStore())
            .header("Content-Disposition","inline; filename=barang.jpg").body(photo.getData());
    }
}
