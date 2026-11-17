package com.lostfound.campus.config;
import com.lostfound.campus.model.Pengguna;
import com.lostfound.campus.repository.PenggunaRepository;
import com.lostfound.campus.service.RegistrationService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.util.Locale;

@Component
public class AdminBootstrap implements ApplicationRunner {
    private final PenggunaRepository users;
    private final PasswordEncoder encoder;
    private final String email, password;
    public AdminBootstrap(PenggunaRepository users, PasswordEncoder encoder,
                          @Value("${app.admin.email:}") String email, @Value("${app.admin.password:}") String password) {
        this.users=users; this.encoder=encoder; this.email=email.strip().toLowerCase(Locale.ROOT); this.password=password;
    }
    @Override @Transactional public void run(ApplicationArguments args) {
        if (email.isEmpty() && password.isEmpty()) return;
        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$") || email.length()>150)
            throw new IllegalStateException("ADMIN_EMAIL harus berupa email yang valid.");
        var existing=users.findByEmailIgnoreCase(email);
        if (existing.isPresent()) {
            if (!existing.get().isAdmin()) throw new IllegalStateException("ADMIN_EMAIL sudah dipakai akun pelapor; tidak dinaikkan otomatis.");
            return;
        }
        RegistrationService.validatePassword(password);
        if (password.length()<12) throw new IllegalStateException("ADMIN_PASSWORD minimal 12 karakter.");
        Pengguna admin=new Pengguna("Petugas Kampus",email,encoder.encode(password),"");
        admin.setRole("admin"); users.save(admin);
    }
}
