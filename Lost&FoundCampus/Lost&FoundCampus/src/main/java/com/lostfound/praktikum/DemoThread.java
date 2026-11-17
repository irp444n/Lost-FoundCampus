package com.lostfound.praktikum;

import com.lostfound.model.Pengguna;
import com.lostfound.service.SistemLostFound;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;

public final class DemoThread {
    public static void main(String[] args) throws Exception {
        Path folder = Files.createTempDirectory("campusfound-thread-");
        for (String baris : jalankan(folder)) System.out.println(baris);
        Files.delete(folder.resolve("riwayat.log"));
        Files.delete(folder);
    }

    // Pemanggil menyediakan direktori khusus data simulasi.
    static List<String> jalankan(Path folder) throws Exception {
        SistemLostFound sistem = new SistemLostFound(folder);
        String sandi = UUID.randomUUID() + "Aa1";
        String emailPemilik = "pemilik-demo@student.uns.ac.id";
        String emailPenemu = "penemu-demo@student.uns.ac.id";
        sistem.daftar(false, "Pemilik demo", emailPemilik, "DEMO01", sandi);
        sistem.daftar(false, "Penemu demo", emailPenemu, "DEMO02", sandi);
        Pengguna pemilik = sistem.masuk(emailPemilik, sandi);
        Pengguna penemu = sistem.masuk(emailPenemu, sandi);

        CountDownLatch mulai = new CountDownLatch(1);
        FutureTask<String> hilang = tugasLapor(sistem, pemilik, true, mulai);
        FutureTask<String> temuan = tugasLapor(sistem, penemu, false, mulai);
        Thread pekerjaHilang = new Thread(hilang, "Pelapor kehilangan");
        Thread pekerjaTemuan = new Thread(temuan, "Pelapor temuan");
        pekerjaHilang.start();
        pekerjaTemuan.start();
        mulai.countDown();
        pekerjaHilang.join();
        pekerjaTemuan.join();

        // get() juga meneruskan exception dari masing-masing thread ke pemanggil.
        String hasilHilang = hilang.get();
        String hasilTemuan = temuan.get();
        SistemLostFound dibukaKembali = new SistemLostFound(folder);
        List<String> klaim = dibukaKembali.riwayat(dibukaKembali.masuk(emailPemilik, sandi))
                .stream().filter(baris -> baris.startsWith("KLM")).toList();
        if (klaim.size() != 1) throw new IllegalStateException("Diharapkan tepat satu pasangan laporan.");
        return List.of(hasilHilang, hasilTemuan, "Jurnal dibuka kembali. " + klaim.get(0));
    }

    private static FutureTask<String> tugasLapor(SistemLostFound sistem, Pengguna pelapor,
                                                  boolean hilang, CountDownLatch mulai) {
        return new FutureTask<>(() -> {
            mulai.await();
            sistem.lapor(pelapor, hilang, "Jam biru", "Tali kain", "KT01", "LK01",
                    LocalDate.of(2025, 1, 1));
            return Thread.currentThread().getName() + " berhasil menyimpan laporan.";
        });
    }
}
