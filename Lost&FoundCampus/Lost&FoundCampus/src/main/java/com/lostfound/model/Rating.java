package com.lostfound.model;
public record Rating(Klaim klaim, Pelapor penulis, int skor, String ulasan) {
    public Rating {
        if (!klaim.status().equals("Selesai") || penulis!=klaim.hilang().pelapor() || skor<1 || skor>5)
            throw new IllegalArgumentException("Rating 1–5 hanya untuk pemilik setelah serah terima.");
    }
}
