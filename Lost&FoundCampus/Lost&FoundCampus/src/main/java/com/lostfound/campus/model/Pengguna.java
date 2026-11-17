package com.lostfound.campus.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Entity
@Table(name="pengguna")
public class Pengguna {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name="id_pengguna")
    private Long idPengguna;

    @Column(nullable=false,length=100)
    private String nama;

    @Column(nullable=false,unique=true,length=150)
    private String email;

    @Column(name="password_hash",nullable=false,length=255)
    private String passwordHash;

    @Column(name="no_whatsapp",nullable=false,length=20)
    private String noWhatsapp;

    @Column(nullable=false,length=20)
    private String role =  "pelapor";

    @Column(name="status_akun",nullable=false,length=20)
    private String statusAkun =  "aktif";

    public Long getIdPengguna() { return idPengguna; }
    public void setIdPengguna(Long idPengguna) { this.idPengguna = idPengguna; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getNoWhatsapp() { return noWhatsapp; }
    public void setNoWhatsapp(String noWhatsapp) { this.noWhatsapp = noWhatsapp; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getStatusAkun() { return statusAkun; }
    public void setStatusAkun(String statusAkun) { this.statusAkun = statusAkun; }
    public Pengguna() {}
    public Pengguna(String nama, String email, String passwordHash, String noWhatsapp) {
        this.nama=nama; this.email=email; this.passwordHash=passwordHash; this.noWhatsapp=noWhatsapp;
    }
    public boolean isAdmin() { return "admin".equals(role); }
}
