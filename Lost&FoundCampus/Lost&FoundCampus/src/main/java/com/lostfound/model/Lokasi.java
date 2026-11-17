package com.lostfound.model;
public final class Lokasi {
    private final String id;
    private String gedung, lantai, area;
    public Lokasi(String id,String gedung,String lantai,String area) {
        this.id=id;
        ubah(gedung,lantai,area);
    }
    public String id() { return id; }
    public String gedung() { return gedung; }
    public String lantai() { return lantai; }
    public String area() { return area; }
    public void ubah(String gedung,String lantai,String area) {
        this.gedung=gedung; this.lantai=lantai; this.area=area;
    }
}
