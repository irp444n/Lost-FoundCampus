package com.lostfound.model;
public final class Pelapor extends Pengguna {
    private final String nim;
    public Pelapor(String id, String nama, String email, String hash, String nim) {
        super(id,nama,email,hash); this.nim=nim;
    }
    public String nim() { return nim; }
    @Override public String tampilkanMenu() { return "1 Lapor hilang | 2 Lapor temuan | 3 Riwayat | 4 Bukti klaim | 5 Rating | 0 Keluar"; }
}
