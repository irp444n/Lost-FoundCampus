package com.lostfound.model;
public final class Admin extends Pengguna {
    private final boolean aktif;
    public Admin(String id, String nama, String email, String hash, boolean aktif) {
        super(id,nama,email,hash); this.aktif=aktif;
    }
    @Override public boolean login(String email,String password) {
        if (!aktif) { logout(); return false; }
        return super.login(email,password);
    }
    @Override public String tampilkanMenu() { return "1 Semua laporan dan klaim | 2 Setujui | 3 Tolak | 4 Serah terima | 5 Tambah kategori | 6 Tambah lokasi | 7 Aktivasi mahasiswa | 8 Kelola pilihan | 0 Keluar"; }
}

