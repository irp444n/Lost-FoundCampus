package com.lostfound.model;
public final class Notifikasi {
    private final Pengguna penerima;
    private final Klaim klaim;
    private final String pesan;
    private boolean dibaca;
    public Notifikasi(Pengguna penerima,Klaim klaim,String pesan) {
        this.penerima=penerima; this.klaim=klaim; this.pesan=pesan;
    }
    public Pengguna penerima() { return penerima; }
    public Klaim klaim() { return klaim; }
    public String pesan() { return pesan; }
    public boolean dibaca() { return dibaca; }
    public void tandaiDibaca() { dibaca=true; }
}
