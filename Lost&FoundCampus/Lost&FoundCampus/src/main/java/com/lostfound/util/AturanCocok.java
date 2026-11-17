package com.lostfound.util;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

public final class AturanCocok {
    public record Hasil(int skor, String alasan) {}
    private AturanCocok() {}

    public static Hasil bandingkan(String hilang, String temuan, boolean kategoriSama,
                                   boolean gedungSama, LocalDate tanggalHilang, LocalDate tanggalTemuan) {
        List<String> alasan=new ArrayList<>();
        int skor=0;
        if (kategoriSama) { skor+=2; alasan.add("Kategori sama (+2)"); }
        if (gedungSama) { skor++; alasan.add("Gedung sama (+1)"); }
        String nama=temuan.toLowerCase(Locale.ROOT);
        for (String kata:hilang.toLowerCase(Locale.ROOT).split("\\s+")) {
            if (kata.length()>=3 && nama.contains(kata)) {
                skor+=2;
                alasan.add("Kata pada nama barang cocok (+2)");
                break;
            }
        }
        if (Math.abs(ChronoUnit.DAYS.between(tanggalHilang,tanggalTemuan))<=7) {
            skor++; alasan.add("Selisih maksimal tujuh hari (+1)");
        }
        assert skor >= 0 && skor <= 6 : "Skor di luar rentang bobot pencocokan";
        return new Hasil(skor,String.join(" · ",alasan));
    }
}
