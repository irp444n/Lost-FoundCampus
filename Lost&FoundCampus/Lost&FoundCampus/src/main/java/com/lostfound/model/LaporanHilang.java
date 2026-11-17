package com.lostfound.model;
import java.time.LocalDate;
public final class LaporanHilang extends Laporan {
    public LaporanHilang(String id,Pelapor pengguna,Barang barang,Lokasi lokasi,LocalDate tanggal) {
        super(id,pengguna,barang,lokasi,tanggal);
    }
    @Override public String jenisLaporan() { return "Kehilangan"; }
    @Override public int hitungSkor(Laporan lain) { return lain instanceof LaporanTemuan ? skorPasangan(this,lain) : 0; }
}
