package com.lostfound.model;
public final class Klaim implements DapatDiringkas {
    private final String id;
    private final LaporanHilang hilang;
    private final LaporanTemuan temuan;
    private String bukti="", status="Menunggu Verifikasi";
    public Klaim(String id,LaporanHilang hilang,LaporanTemuan temuan) {
        this.id=id; this.hilang=hilang; this.temuan=temuan;
        hilang.ubahStatus("Menunggu Verifikasi","Dalam Proses Klaim");
        temuan.ubahStatus("Menunggu Verifikasi","Dalam Proses Klaim");
    }
    public String id() { return id; }
    public LaporanHilang hilang() { return hilang; }
    public LaporanTemuan temuan() { return temuan; }
    public String bukti() { return bukti; }
    public String status() { return status; }
    private void menunggu() {
        if (!status.equals("Menunggu Verifikasi")) throw new IllegalArgumentException("Klaim sudah diproses.");
    }
    public void bukti(String nilai) { menunggu(); bukti=nilai; }
    public void putuskan(boolean setuju) {
        menunggu();
        if (bukti.isBlank()) throw new IllegalArgumentException("Bukti kepemilikan belum diisi.");
        status=setuju?"Disetujui":"Ditolak";
        if (!setuju) { hilang.ubahStatus("Menunggu Pencocokan","Hilang"); temuan.ubahStatus("Menunggu Pencocokan","Ditemukan"); }
    }
    public void serahkan() {
        if (!status.equals("Disetujui")) throw new IllegalArgumentException("Klaim harus disetujui.");
        status="Selesai";
        hilang.ubahStatus("Selesai","Selesai"); temuan.ubahStatus("Selesai","Selesai");
    }
    @Override public String ringkasan() { return id+" | "+hilang.id()+" + "+temuan.id()+" | "+status; }
}
