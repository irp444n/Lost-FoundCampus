# Hasil verifikasi

## Kartu barang, chat kecocokan, dan rating pengguna · 19 November 2026

| Pemeriksaan | Hasil |
|---|---|
| Maven H2 dan MySQL Laragon 8.4.3 | Masing-masing 32 pengujian lulus, termasuk 8 pengujian ruang diskusi dan 4 pengujian rating pengguna. Database dan akun MySQL sementara dibersihkan setelah pengujian. |
| Chat sebelum klaim | Ruang dibuat dari kecocokan. Kedua pelapor dapat membaca/mengirim; pihak luar dan petugas tidak dapat membuka isi chat. CSRF, escaping, pesan kosong/terlalu panjang, serta pengiriman ulang diuji. |
| Pengiriman dan pembukaan serentak | Permintaan yang sama menghasilkan satu pesan, satu notifikasi, dan satu ruang per pasangan laporan. Perhitungan ulang kecocokan mempertahankan riwayat. |
| Penutupan chat | Klaim selesai/ditolak/ditarik, laporan dibatalkan, dan penggunaan barang oleh klaim pasangan lain diuji. Riwayat tetap dapat dibaca. |
| Rating dua arah | Pemilik dan penemu masing-masing dapat menilai sekali setelah klaim selesai. Pengguna luar, penilaian diri, nilai di luar 1–5, dan duplikasi ditolak. Rating layanan lama tidak diubah dan tidak masuk agregat reputasi. |
| Browser Edge | Dua akun sintetis mendaftar, menerbitkan kehilangan/temuan, mengeklik foto kartu, bertukar pesan sebelum klaim, mengajukan klaim, menerima persetujuan/serah terima petugas, lalu saling menilai 5 dan 4. Rata-rata, jumlah rating, dan riwayat chat diperiksa. |
| Tata letak | Beranda, detail laporan, daftar diskusi, ruang chat, dan klaim diperiksa pada lebar 390 dan 1440 piksel tanpa luapan horizontal. Screenshot chat desktop dan rating mobile diperiksa. |
| Pemasangan lokal | Database dan JAR lama dicadangkan. Migrasi V7/V8 berhasil, 4 akun dan 4 laporan tetap ada, serta satu saran kecocokan lama memperoleh ruang chat. Beranda localhost:8080 memberi HTTP 200 dengan kartu yang bisa diklik. |

Pengujian browser memakai server dan H2 sementara pada port 18085. Tidak ada akun atau laporan pengujian yang ditambahkan ke data aplikasi utama. Chat menyediakan tombol **Muat pesan terbaru**, belum pembaruan otomatis secara real-time.

## Versi final lokal · 17 November 2026

| Pemeriksaan | Hasil |
|---|---|
| Suite Maven pada H2, kemudian pada MySQL Laragon 8.4.3 | Masing-masing 20 pengujian lulus: 15 integrasi web, 1 pembatas login, 2 alur praktikum, 1 uji dua thread, 1 uji form Swing. Suite MySQL memakai database dan akun uji tersendiri. |
| Percakapan setelah persetujuan | Pengirim dan penemu dapat berkomunikasi. Akses pengguna lain ditolak; isi pesan di-escape saat ditampilkan. Pengiriman sesudah serah terima ditolak. |
| Web final | Enam migrasi Flyway berhasil di database campusfound. Akun, profil, pilihan master, dan riwayat lokal dipindahkan dari H2 melalui transaksi dengan pemeriksaan jumlah baris. |
| Browser | Beranda, login dan pendaftaran memberi HTTP 200 di Edge pada lebar 390 dan 1440 piksel tanpa luapan horizontal. |
| Praktikum PBO | Peluncur thread menyimpan satu laporan kehilangan dan satu laporan temuan. Jurnal dibuka ulang dan menghasilkan satu klaim. Pengujian Swing memicu tombol Cari dan Reset pada EDT. |
| Praktikum Basis Data | Contoh JOIN dan procedure menemukan satu kunci loker. Function menghasilkan 3 hari. ROLLBACK memulihkan status OPEN dan membatalkan audit trigger. Hak SELECT pada view berhasil diberikan lalu dicabut. |
| Backup dan restore | Dump SQL database sintetis dibuat dengan utilitas MySQL, lalu dipulihkan ke skema kosong. Procedure, function, trigger dan data contoh diperiksa pada salinan tersebut. |

Pemeriksaan ini dilakukan pada komputer lokal dengan JDK 25. Belum dilakukan pengujian jaringan kampus, perangkat HP fisik, atau penerapan di server UNS.

## Catatan pengujian sebelumnya · 3 November 2026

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
- Akun mahasiswa langsung aktif setelah registrasi dengan domain kampus.
