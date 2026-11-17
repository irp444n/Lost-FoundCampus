package com.lostfound.model;
public final class Barang {
    private final String nama, deskripsi;
    private final Kategori kategori;
    private String status;
    public Barang(String nama,String deskripsi,Kategori kategori,String status) {
        this.nama=nama; this.deskripsi=deskripsi; this.kategori=kategori; this.status=status;
    }
    public Barang(String nama,Kategori kategori,String status) { this(nama,"",kategori,status); }
    public String nama() { return nama; }
    public String deskripsi() { return deskripsi; }
    public Kategori kategori() { return kategori; }
    public String status() { return status; }
    void ubahStatus(String nilai) { status=nilai; }
}
