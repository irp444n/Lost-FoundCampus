package com.lostfound.campus.controller;
import com.lostfound.campus.service.RegistrationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class UIController {
    private final RegistrationService registration;
    public UIController(RegistrationService registration) { this.registration=registration; }
    @GetMapping("/login") public String login() { return "login"; }
    @GetMapping("/register") public String register() { return "register"; }
    @PostMapping("/register")
    public String register(@RequestParam String fullName,@RequestParam String email,@RequestParam String whatsapp,
                           @RequestParam String reporterType,@RequestParam String studentNumber,@RequestParam String unit,
                           @RequestParam String password,@RequestParam String confirmPassword,Model model,RedirectAttributes redirect) {
        try {
            if(!password.equals(confirmPassword)) throw new IllegalArgumentException("Konfirmasi kata sandi tidak cocok.");
            registration.register(fullName,email,whatsapp,reporterType,studentNumber,unit,password);
            redirect.addFlashAttribute("successMessage",registration.requiresApproval()
                ? "Pendaftaran tersimpan. Hubungi petugas layanan kampus untuk pemeriksaan identitas dan aktivasi akun."
                : "Akun berhasil dibuat. Silakan masuk.");
            return "redirect:/login";
        } catch(IllegalArgumentException ex) { model.addAttribute("errorMessage",ex.getMessage()); }
          catch(DataIntegrityViolationException ex) { model.addAttribute("errorMessage","Email atau nomor induk sudah terdaftar."); }
        model.addAttribute("fullName",fullName);model.addAttribute("email",email);model.addAttribute("whatsapp",whatsapp);
        model.addAttribute("reporterType",reporterType);model.addAttribute("studentNumber",studentNumber);model.addAttribute("unit",unit);
        return "register";
    }
}
