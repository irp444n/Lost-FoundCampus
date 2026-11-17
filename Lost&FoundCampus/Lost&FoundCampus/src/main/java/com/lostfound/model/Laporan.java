package com.lostfound.model;
import java.time.LocalDate;



public abstract class Laporan implements DapatDiringkas {
    private final String id;
    private final Pelapor pelapor;
    private final Barang barang;
    private final Lokasi lokasi;
    private final LocalDate tanggal;
    private String status = "Menunggu Pencocokan";
    protected Laporan(String id,Pelapor pelapor,Barang barang,Lokasi lokasi,LocalDate tanggal) {
        this.id=id; this.pelapor=pelapor; this.barang=barang; this.lokasi=lokasi; this.tanggal=tanggal;
    }
    public String id() { return id; }
    public Pelapor pelapor() { return pelapor; }
    public Barang barang() { return barang; }
    public Lokasi lokasi() { return lokasi; }
    public boolean terbuka() { return status.equals("Menunggu Pencocokan"); }
    public abstract String jenisLaporan();
    public abstract int hitungSkor(Laporan lain);
    protected static int skorPasangan(Laporan hilang,Laporan temuan) {
        return com.lostfound.util.AturanCocok.bandingkan(hilang.barang.nama(),temuan.barang.nama(),
            hilang.barang.kategori().equals(temuan.barang.kategori()),
            hilang.lokasi.gedung().equalsIgnoreCase(temuan.lokasi.gedung()),
            hilang.tanggal,temuan.tanggal).skor();
    }
    void ubahStatus(String laporan,String barang) { status=laporan; this.barang.ubahStatus(barang); }
    @Override public String ringkasan() {
        return jenisLaporan()+" "+id+" | "+barang.nama()+" | "+lokasi.gedung()+" | "+status+" | "+barang.status();
    }
}
