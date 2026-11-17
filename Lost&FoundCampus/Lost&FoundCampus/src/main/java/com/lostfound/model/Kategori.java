package com.lostfound.model;
public final class Kategori {
    private final String id;
    private String nama;
    public Kategori(String id,String nama) { this.id=id; this.nama=nama; }
    public String id() { return id; }
    public String nama() { return nama; }
    public void ubah(String nama) { this.nama=nama; }
}
