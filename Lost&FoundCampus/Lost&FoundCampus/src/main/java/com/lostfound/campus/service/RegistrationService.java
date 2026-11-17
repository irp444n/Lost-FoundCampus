package com.lostfound.campus.service;
import com.lostfound.campus.model.*;
import com.lostfound.campus.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
public class RegistrationService {
    private final PenggunaRepository users;
    private final PelaporRepository reporters;
    private final PasswordEncoder encoder;
    private final Set<String> allowedDomains;
    private final boolean requiresApproval;
    public RegistrationService(PenggunaRepository users, PelaporRepository reporters, PasswordEncoder encoder,
                               @Value("${app.allowed-email-domains:}") String domains,
                               @Value("${app.registration-requires-approval:true}") boolean requiresApproval) {
        this.users=users; this.reporters=reporters; this.encoder=encoder;
        this.requiresApproval=requiresApproval;
        allowedDomains=new HashSet<>();
        for (String domain: domains.split(",")) if (!domain.isBlank()) allowedDomains.add(domain.strip().toLowerCase(Locale.ROOT));
    }
    public static void validatePassword(String password) {
        if (password == null || password.length() < 8 || password.getBytes(StandardCharsets.UTF_8).length > 72
            || !password.matches("(?s).*[A-Za-z].*") || !password.matches("(?s).*[0-9].*"))
            throw new IllegalArgumentException("Kata sandi harus 8–72 byte dan memuat huruf serta angka.");
    }
    @Transactional
    public void register(String nama, String email, String whatsapp, String type, String number, String unit, String password) {
        nama=required(nama,100); email=required(email,150).toLowerCase(Locale.ROOT);
        number=required(number,30); unit=required(unit,150);
        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) throw new IllegalArgumentException("Format email tidak valid.");
        if (!allowedDomains.isEmpty() && !allowedDomains.contains(email.substring(email.lastIndexOf('@')+1)))
            throw new IllegalArgumentException("Gunakan alamat email dengan domain kampus yang diizinkan.");
        if (!Set.of("mahasiswa","dosen","tendik").contains(type)) throw new IllegalArgumentException("Pilih tipe pelapor yang valid.");
        whatsapp=required(whatsapp,30).replaceAll("[\\s()-]","");
        if (whatsapp.startsWith("08")) whatsapp="62"+whatsapp.substring(1);
        if (whatsapp.startsWith("+62")) whatsapp=whatsapp.substring(1);
        if (!whatsapp.matches("628[0-9]{8,11}")) throw new IllegalArgumentException("Nomor WhatsApp harus berformat 08xx atau +628xx.");
        validatePassword(password);
        if (users.existsByEmailIgnoreCase(email) || reporters.existsByNomorInduk(number))
            throw new IllegalArgumentException("Email atau nomor induk sudah terdaftar.");
        Pengguna user=new Pengguna(nama,email,encoder.encode(password),whatsapp);
        if (requiresApproval) user.setStatusAkun("nonaktif");
        users.save(user);
        reporters.saveAndFlush(new Pelapor(user,type,number,unit));
    }
    private String required(String value, int max) {
        if (value == null || value.isBlank() || value.strip().length()>max)
            throw new IllegalArgumentException("Lengkapi semua data dan periksa panjang isian.");
        return value.strip();
    }
    public boolean requiresApproval() { return requiresApproval; }
}
