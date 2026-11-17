package com.lostfound.campus.service;
import com.lostfound.campus.model.Pengguna;
import com.lostfound.campus.repository.PenggunaRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

@Service
public class Accounts {
    private final PenggunaRepository users;
    public Accounts(PenggunaRepository users) { this.users=users; }
    public Pengguna optional(Authentication auth) {
        if (auth == null || auth instanceof AnonymousAuthenticationToken) return null;
        return users.findByEmailIgnoreCase(auth.getName()).filter(u -> "aktif".equals(u.getStatusAkun())).orElse(null);
    }
    public Pengguna require(Authentication auth) {
        Pengguna user=optional(auth);
        if (user==null) throw new AccessDeniedException("Silakan masuk kembali.");
        return user;
    }
    public void admin(Pengguna user) {
        if (user == null || !user.isAdmin()) throw new AccessDeniedException("Hanya petugas yang dapat melakukan tindakan ini.");
    }
}
