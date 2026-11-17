package com.lostfound.model;
import java.time.LocalDate;
public final class LaporanTemuan extends Laporan {
    public LaporanTemuan(String id,Pelapor pengguna,Barang barang,Lokasi lokasi,LocalDate tanggal) {
        super(id,pengguna,barang,lokasi,tanggal);
    }
    @Override public String jenisLaporan() { return "Penemuan"; }
    @Override public int hitungSkor(Laporan lain) { return lain instanceof LaporanHilang ? skorPasangan(lain,this) : 0; }
}
