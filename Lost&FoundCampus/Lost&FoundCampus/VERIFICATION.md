# Hasil verifikasi · 3 November 2026

Lingkungan lokal: Windows, JDK Temurin 25.0.4.1, Maven 3.9.6, target bytecode Java 17.

| Pemeriksaan | Hasil |
|---|---|
| Integrasi H2 | 14 pengujian lulus |
| Integrasi MySQL 8.4.3 | 14 pengujian lulus |
| Pembatasan percobaan login | 1 pengujian lulus pada masing-masing run |
| Dua klaim bersamaan pada temuan sama | Tepat satu berhasil; satu ditolak |
| Rendering semua halaman mahasiswa/petugas | Lulus melalui MockMvc |
| Login salah, akun nonaktif, CSRF, akses milik pengguna lain | Ditolak sesuai pengujian |
| Kerahasiaan kontak, ciri rahasia, dan bukti | Lulus |
| Foto palsu/terlalu besar/terlalu banyak | Ditolak tanpa menyimpan laporan |
| Migrasi Flyway baru + validasi Hibernate | Lulus pada H2 dan MySQL |
| Build executable JAR | Berhasil |
| Halaman utama desktop, halaman utama dan pendaftaran 390 px | Diperiksa di browser lokal |
| git diff --check | Lulus setelah normalisasi whitespace |

Koreksi saat QA: markup option HTML; nama fragmen header bertabrakan dengan selector tag nav; kontras tombol daftar; flush fixture sebelum membuat ulang akun pada transaksi tes MySQL.

MySQL pengujian memakai data directory dan port tersendiri, tanpa mengubah database Laragon pengguna. Layanannya dihentikan setelah pengujian. Fixture menggunakan data sintetis, bukan data mahasiswa nyata.

Perubahan terakhir setelah run MySQL hanya menyentuh nama fragmen HTML, pemeriksaan regresi menu publik, normalisasi whitespace, dan warna tombol. Run H2/regresi menu publik lulus setelah perbaikan fragmen; perubahan warna tombol memperbaiki aturan CSS yang sebelumnya menimpa warna teks; screenshot setelah perubahan terakhir belum diperiksa ulang.

## Batas verifikasi

- Belum menjalankan Docker Compose, GitHub Actions, atau runtime Java 17 secara lokal. CI disiapkan untuk Java 17/25 dan MySQL 8.4.
- Belum deployment ke server UNS, uji beban, uji perangkat fisik, audit aksesibilitas formal, maupun uji backup/restore produksi.
- Flyway bawaan dependency management memberi peringatan bahwa MySQL 8.4 lebih baru daripada versi yang tercantum sebagai diuji upstream. Migrasi serta seluruh pengujian aplikasi di MySQL 8.4.3 berhasil; uji migrasi pada staging tetap diperlukan sebelum upgrade produksi.
- Verifikasi identitas mahasiswa melalui aktivasi petugas, bukan email OTP atau SSO otomatis.
