package com.lostfound.campus.controller;

import com.lostfound.campus.service.Accounts;
import com.lostfound.campus.service.RuangDiskusi;
import java.util.UUID;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class DiskusiController {
    private final Accounts accounts;
    private final RuangDiskusi diskusi;
    public DiskusiController(Accounts accounts,RuangDiskusi diskusi) { this.accounts=accounts;this.diskusi=diskusi; }

    @GetMapping("/diskusi")
    public String daftar(Authentication auth,@RequestParam(defaultValue="0") int page,Model model) {
        int halaman=Math.max(0,page);
        var daftar=diskusi.daftar(accounts.require(auth),halaman);
        model.addAttribute("ruangan",daftar.stream().limit(20).toList());
        model.addAttribute("page",halaman);
        model.addAttribute("berikutnya",daftar.size()>20);
        return "diskusi";
    }
    @PostMapping("/diskusi/buka")
    public String buka(@RequestParam long lostId,@RequestParam long foundId,Authentication auth) {
        return "redirect:/diskusi/"+diskusi.buka(lostId,foundId,accounts.require(auth));
    }
    @GetMapping("/diskusi/{id}")
    public String ruang(@PathVariable long id,@RequestParam(required=false) Long sebelum,Authentication auth,Model model) {
        var user=accounts.require(auth);
        model.addAttribute("ruang",diskusi.lihat(id,user));
        model.addAttribute("pesan",diskusi.baca(id,user,sebelum));
        model.addAttribute("requestId",UUID.randomUUID().toString());
        return "ruang-diskusi";
    }
    @PostMapping("/diskusi/{id}/pesan")
    public String kirim(@PathVariable long id,@RequestParam String isi,@RequestParam String requestId,Authentication auth) {
        diskusi.kirim(id,accounts.require(auth),isi,requestId);
        return "redirect:/diskusi/"+id+"#pesan";
    }
}

