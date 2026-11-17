package com.lostfound;

import com.lostfound.model.*;
import com.lostfound.service.SistemLostFound;
import java.io.*;
import java.nio.channels.FileChannel;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;

/** Entry point konsol praktikum, terpisah dari HTTP dan database web. */
public final class Main {
    private final Scanner input=new Scanner(System.in);
    private final SistemLostFound sistem;
    private Main(SistemLostFound sistem) { this.sistem=sistem; }
    public static void main(String[] args) throws IOException {
        Path folder=Path.of(System.getProperty("campus.data","data/praktikum"));
        Files.createDirectories(folder);
        try(var channel=FileChannel.open(folder.resolve("sesi.lock"),StandardOpenOption.WRITE,StandardOpenOption.CREATE);
            var lock=channel.tryLock()) {
            if(lock==null) { System.out.println("Konsol lain sedang memakai data ini."); return; }
            Main app=new Main(new SistemLostFound(folder));
            try {
                if(Arrays.asList(args).contains("--petugas")) app.daftar(true);
                app.jalankan();
            } catch(NoSuchElementException akhir) { System.out.println("Sesi ditutup."); }
        }
    }
    private String baca(String label) {
        System.out.print(label+" > "); return input.nextLine().strip();
    }
    private String password() {
        Console console=System.console();
        if(console==null) return baca("Kata sandi");
        char[] value=console.readPassword("Kata sandi > ");
        try { return new String(value); } finally { Arrays.fill(value,'\0'); }
    }
    private void daftar(boolean admin) throws IOException {
        sistem.daftar(admin,baca("Nama"),baca("Email"),baca("NIM/NIP"),password());
        System.out.println(admin?"Petugas dibuat.":"Terdaftar. Tunggu aktivasi petugas.");
    }
    private void jalankan() throws IOException {
        while(true) {
            try {
                switch(baca("CampusFound UNS | 1 Daftar | 2 Masuk | 0 Tutup")) {
                    case "1" -> daftar(false);
                    case "2" -> menu(sistem.masuk(baca("Email"),password()));
                    case "0" -> { return; }
                    default -> System.out.println("Pilih 0, 1, atau 2.");
                }
            } catch(IllegalArgumentException e) { System.out.println(e.getMessage()); }
        }
    }
    private void menu(Pengguna user) throws IOException {
        try {
            while(true) {
                String aksi=baca(user.tampilkanMenu()+" | P Profil | S Ubah sandi");
                if(aksi.equals("0")) return;
                try {
                    if(aksi.equalsIgnoreCase("P")) {
                        System.out.println(user.nama()+" | "+user.email()+" | "+user.whatsapp());
                        sistem.profil(user,baca("Nama"),baca("WhatsApp (08 atau 628)"));
                    } else if(aksi.equalsIgnoreCase("S")) {
                        System.out.println("Masukkan kata sandi lama kemudian yang baru.");
                        sistem.password(user,password(),password());
                    } else if(user instanceof Admin) petugas(user,aksi); else mahasiswa(user,aksi);
                } catch(IllegalArgumentException | DateTimeParseException e) { System.out.println("Periksa isian: "+e.getMessage()); }
            }
        } finally { user.logout(); }
    }
    private void mahasiswa(Pengguna u,String aksi) throws IOException {
        switch(aksi) {
            case "1","2" -> {
                sistem.pilihan().forEach(System.out::println);
                sistem.lapor(u,aksi.equals("1"),baca("Nama barang"),baca("Deskripsi"),baca("ID kategori"),baca("ID lokasi"),
                    LocalDate.parse(baca("Tanggal kejadian (yyyy-MM-dd)")));
                sistem.riwayat(u).forEach(System.out::println);
            }
            case "3" -> {
                sistem.riwayat(u).forEach(System.out::println);
                sistem.bacaNotifikasi(u);
            }
            case "4" -> sistem.bukti(u,baca("ID klaim"),baca("Bukti kepemilikan"));
            case "5" -> sistem.nilai(u,baca("ID klaim"),Integer.parseInt(baca("Rating 1–5")),baca("Ulasan"));
            default -> System.out.println("Pilihan tidak tersedia.");
        }
    }
    private void petugas(Pengguna u,String aksi) throws IOException {
        switch(aksi) {
            case "1" -> sistem.riwayat(u).forEach(System.out::println);
            case "2","3" -> sistem.verifikasi(u,baca("ID klaim"),aksi.equals("2"));
            case "4" -> sistem.serahkan(u,baca("ID klaim"));
            case "5" -> sistem.tambahKategori(u,baca("Nama kategori"));
            case "6" -> sistem.tambahLokasi(u,baca("Gedung"),baca("Lantai"),baca("Area"));
            case "7" -> sistem.aktifkan(u,baca("ID pelapor setelah pemeriksaan NIM"));
            case "8" -> {
                sistem.pilihan().forEach(System.out::println);
                switch(baca("1 Ubah kategori | 2 Ubah lokasi | 3 Hapus pilihan")) {
                    case "1" -> sistem.ubahKategori(u,baca("ID kategori"),baca("Nama baru"));
                    case "2" -> sistem.ubahLokasi(u,baca("ID lokasi"),baca("Gedung"),baca("Lantai"),baca("Area"));
                    case "3" -> sistem.hapusMaster(u,baca("ID kategori/lokasi"));
                    default -> System.out.println("Pilihan tidak tersedia.");
                }
            }
            default -> System.out.println("Pilihan tidak tersedia.");
        }
    }
}
