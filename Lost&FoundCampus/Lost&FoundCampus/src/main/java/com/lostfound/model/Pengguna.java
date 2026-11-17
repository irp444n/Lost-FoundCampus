package com.lostfound.model;
import com.lostfound.util.Kredensial;
public class Pengguna implements DapatLogin {
    private final String id, email;
    private String nama, hash, whatsapp="";
    private boolean masuk;
    protected Pengguna(String id, String nama, String email, String hash) {
        this.id=id; this.nama=nama; this.email=email; this.hash=hash;
    }
    public String id() { return id; }
    public String nama() { return nama; }
    public String email() { return email; }
    public String whatsapp() { return whatsapp; }
    public void updateProfil(String nama, String whatsapp) {
        if (nama.isBlank() || !whatsapp.matches("(?:08|628)[0-9]{8,11}"))
            throw new IllegalArgumentException("Isi nama dan nomor WhatsApp Indonesia tanpa spasi.");
        this.nama=nama.strip();
        this.whatsapp=whatsapp;
    }
    public boolean cocokPassword(String password) { return Kredensial.cocok(password,hash); }
    public void gantiHash(String nilai) { hash=nilai; }
    public boolean sedangLogin() { return masuk; }
    public boolean login(String email, String password) {
        masuk=this.email.equalsIgnoreCase(email) && Kredensial.cocok(password, hash);
        return masuk;
    }
    public void logout() { masuk=false; }
    public String tampilkanMenu() { return "Profil | Keluar"; }
}
