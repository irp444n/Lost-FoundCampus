# Menjalankan CampusFound UNS

Untuk versi final di Windows ikuti [cara menjalankan web dengan Laragon dan mengelola database lewat HeidiSQL](laragon/README.md). Untuk presentasi tersedia [pemetaan kedua RPS dan urutan demo](PRESENTASI-RPS.md), [praktikum Swing dan thread](praktikum/README.md), serta [lab SQL](basis-data/README.md).

## Lingkungan lokal

Prasyarat: JDK 17–25 dan Maven 3.6.3+. Maven 3.9.6 yang sudah ada di repo dapat digunakan di Windows. Versi Spring Boot 3.5.16 mendukung Java 17–25 ([dokumentasi resmi](https://docs.spring.io/spring-boot/3.5/system-requirements.html)).

Dari root repo, masuk ke folder aplikasi; tanda kutip diperlukan karena nama folder mengandung `&`:

```powershell
Set-Location 'Lost&FoundCampus/Lost&FoundCampus'
$env:JAVA_HOME = 'C:\path\to\jdk-17'
& './apache-maven-3.9.6/bin/mvn.cmd' test
& './apache-maven-3.9.6/bin/mvn.cmd' spring-boot:run
```

Atau gunakan `mvn test` / `mvn spring-boot:run` jika Maven tersedia di PATH. Buka [localhost:8080](http://localhost:8080). Profil default `dev` menggunakan H2 berbasis berkas di `data/campus.mv.db`, mengikat server hanya ke localhost, dan menyimpan data setelah restart. Tidak ada data contoh yang ditambahkan otomatis. `run.bat` adalah pintasan Windows setelah JAVA_HOME diatur.

Jangan menjalankan dua proses pada database H2 berkas yang sama. H2 hanya untuk pengembangan lokal; gunakan MySQL untuk layanan kampus.

### Membuat petugas pertama

Isi environment variable melalui terminal atau pengelola secret sebelum menjalankan aplikasi:

- `ADMIN_EMAIL`: email petugas resmi yang ditunjuk.
- `ADMIN_PASSWORD`: kata sandi unik minimal 12 karakter, memuat huruf dan angka, maksimal 72 byte.
- Setelah akun dibuat, hapus `ADMIN_PASSWORD` dari environment dan jalankan ulang. Akun admin yang sudah ada tidak direset.
- Email admin yang sudah dipakai akun mahasiswa ditolak; aplikasi tidak menaikkan peran mahasiswa secara otomatis.
- Tidak ada kredensial demo atau admin bawaan.

### Pendaftaran mahasiswa

Domain default adalah `student.uns.ac.id` dan pencocokan domain bersifat tepat, bukan suffix bebas. Akun baru langsung aktif setelah pendaftaran berhasil. Nama, NIM, unit, dan kontak tersedia untuk petugas.

Validasi format domain memeriksa domain alamat yang didaftarkan.

## Alur penggunaan

1. Petugas menyesuaikan kategori dan nama gedung melalui **Kategori & lokasi**. Data awal lokasi bersifat umum, bukan daftar gedung UNS yang telah diverifikasi.
2. Mahasiswa mendaftar dan langsung dapat masuk.
3. Pelapor membuat laporan kehilangan atau penemuan. Penemuan wajib memiliki foto dan catatan penyimpanan.
4. Foto, judul, dan seluruh area kartu barang dapat diklik untuk membuka detail. Sistem menyimpan saran kecocokan beserta alasannya; kedua pihak mendapat notifikasi dan ruang chat pasangan laporan.
5. Buka **Chat barang** di menu atau **Chat untuk validasi** pada saran kecocokan. Pemilik dan penemu dapat membandingkan ciri barang sebelum klaim dibuat. Jika cocok, pemilik memilih laporan kehilangan miliknya saat mengajukan klaim pada barang temuan. Bukti harus 30–2000 karakter.
6. Kedua laporan dikunci selama klaim berlangsung. Petugas membandingkan bukti dengan ciri rahasia penemu.
7. Penolakan harus disertai alasan dan membuka kembali kedua laporan. Pengaju dapat menarik klaim yang belum diperiksa.
8. Setelah disetujui, pemilik dan penemu dapat melihat kontak dan melanjutkan chat pasangan laporan untuk menyepakati serah terima. Penerima pesan mendapat notifikasi. Petugas mencatat nama penerima dan menyelesaikan klaim. Riwayat percakapan tetap bisa dibaca oleh kedua peserta.
9. Laporan selesai/dibatalkan hilang dari pencarian publik dan tetap tersedia di riwayat sesuai hak akses.
10. Setelah serah terima selesai, pemilik dan penemu masing-masing dapat memberi satu penilaian 1–5 dan ulasan opsional kepada pihak lainnya melalui halaman klaim. Rata-rata serta jumlah penilaian pengguna ditampilkan pada detail laporan dan halaman klaim.

### Chat kecocokan dan penilaian pengguna

Satu pasangan laporan memiliki satu ruang chat, termasuk saran kecocokan yang sudah ada sebelum pembaruan. Hanya kedua pelapor dapat membaca dan mengirim pesan. Pesan maksimal 1.000 karakter, ditampilkan dalam halaman berisi 20 pesan, dan dapat diperbarui melalui **Muat pesan terbaru**. Pengiriman ulang form yang sama tidak menggandakan pesan atau notifikasi. Chat belum memakai pembaruan otomatis secara real-time.

Chat terbuka ketika kedua laporan masih terbuka atau klaim pasangan tersebut menunggu pemeriksaan/disetujui. Sesudah klaim selesai, ditolak, ditarik, atau salah satu laporan diproses pada pasangan lain, chat menjadi riwayat yang hanya bisa dibaca. Diskusi membantu pemeriksaan ciri barang; keputusan verifikasi dan pencatatan serah terima tetap dilakukan petugas.

Penilaian ditujukan kepada pengguna pasangan klaim dan penerimanya ditentukan server. Pengguna luar tidak dapat menilai, dan penilaian tidak dapat dikirim dua kali untuk klaim yang sama. Penilaian layanan versi lama tetap tersimpan terpisah serta tidak dimasukkan ke rata-rata reputasi pengguna. Percakapan klaim versi lama juga tetap dapat dibaca di halaman klaim.

Pasangan laporan yang pernah diklaim tidak dapat diajukan ulang secara mandiri. Pengajuan ulang oleh petugas belum disediakan di versi ini; verifikasi bukti secara teliti sebelum menolak.

## Data dan keamanan

- Spring Security memeriksa hash BCrypt dan status akun. Semua POST memerlukan CSRF; logout juga POST. ID pemilik diambil dari sesi, bukan form.
- Kontak tidak muncul di halaman publik. Bukti hanya untuk pengaju/petugas; ciri rahasia hanya untuk penemu/petugas. Laporan selesai hanya untuk pemilik, petugas, dan pihak pada klaim yang disetujui.
- Foto JPG/PNG maksimal 2 MB per berkas, maksimal 3, maksimal 4096 piksel per sisi dan 12 megapiksel. Foto didekode dan dikodekan ulang menjadi JPEG untuk membuang metadata/isi tambahan; sisi terpanjang diperkecil menjadi 1600 piksel.
- Foto disimpan sebagai BLOB bersama laporan dalam transaksi database. Backup database mencakup foto. WebP belum didukung.
- Laporan dan klaim memakai optimistic version serta penguncian baris untuk perubahan status. Kedua laporan dikunci menurut urutan ID agar klaim bersamaan tidak mendapat barang yang sama.
- Pencarian dipaginasi 12 laporan; filter digabung dengan AND. Semua waktu tampilan mengikuti WIB.
- Login/registrasi dibatasi 5 percobaan per IP+email dan 30 per IP per menit. Limiter lokal pada satu proses; gunakan limiter terpusat/reverse proxy jika menjalankan banyak instance.
- Aset CSS/JS lokal dan Content Security Policy membatasi sumber ke origin sendiri.
- Penonaktifan akun berlaku pada permintaan berikutnya, termasuk sesi yang sudah login.

## Build dan pengujian

```sh
mvn -B -ntp verify
java -jar target/campus-0.0.1-SNAPSHOT.jar
```

Tes integrasi memeriksa registrasi/login, domain UNS, CSRF, otorisasi, validasi foto, kerahasiaan dan escaping, edit/version, pencarian/paginasi, pencocokan, chat pasangan laporan, penilaian dua arah, transisi klaim, klaim bersamaan, aktivasi akun, serta rendering halaman. Tes rate limiter memastikan respons 429 dan Retry-After.

Profil test menggunakan H2 in-memory. Untuk menguji MySQL, siapkan **database kosong khusus tes**, lalu set `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, dan `SPRING_DATASOURCE_PASSWORD` sebelum menjalankan `mvn test`. **Jangan arahkan tes ke database produksi**; tes menghapus data fixture.

CI GitHub Actions disiapkan untuk Java 17/25 serta MySQL 8.4. CI baru berjalan setelah perubahan dikirim ke GitHub.

Jika drive sistem sempit, ubah cache dan keluaran build:

```powershell
& './apache-maven-3.9.6/bin/mvn.cmd' '-Dmaven.repo.local=D:/CampusFound-build-cache/maven-repository' '-Dcampus.build-dir=D:/CampusFound-build-cache/target' verify
```

## Deployment MySQL dan HTTPS

Konfigurasi produksi tidak mempunyai kredensial database default:

| Variabel | Isi |
|---|---|
| SPRING_PROFILES_ACTIVE | prod |
| DB_URL | jdbc:mysql://host:3306/campus?serverTimezone=Asia/Jakarta |
| DB_USERNAME | Pengguna database khusus aplikasi |
| DB_PASSWORD | Secret database |
| ADMIN_EMAIL / ADMIN_PASSWORD | Bootstrap petugas pertama |
| ALLOWED_EMAIL_DOMAINS | student.uns.ac.id |
| MATCH_THRESHOLD | 50 (0–100) |
| PORT | 8080 |

1. Siapkan database MySQL 8.4 dengan utf8mb4. Gunakan pengguna aplikasi khusus, bukan root.
2. Set variabel di atas, lalu jalankan JAR. Flyway menjalankan migrasi; Hibernate hanya memvalidasi skema, tidak mengubahnya otomatis.
3. Jalankan di belakang reverse proxy HTTPS yang tepercaya. Cookie produksi memakai Secure, HttpOnly, dan SameSite=Lax. Jangan membuka port aplikasi/database ke internet.
4. Contoh konfigurasi Caddy ada di `deploy/Caddyfile`; ganti domain placeholder dengan DNS yang benar.
5. Jadwalkan backup database terenkripsi, simpan di lokasi terpisah, tetapkan retensi, dan uji restore. Foto berada di database sehingga ukuran backup mengikuti volume unggahan.
6. Jalankan pemeriksaan penerimaan di bawah bersama petugas kampus sebelum peluncuran.

### Docker Compose (opsional)

`Dockerfile` dan `compose.yaml` tersedia untuk server yang memiliki Docker. Salin `.env.example` menjadi `.env`, isi secret yang kuat dan email petugas, lalu jalankan:

```sh
docker compose up --build -d
docker compose logs -f app
```

App hanya diekspos di localhost:8080 untuk reverse proxy host. MySQL tidak diekspos ke host. Cookie Secure pada profil prod berarti alur login harus dibuka lewat domain **HTTPS**, bukan HTTP langsung. Hapus ADMIN_PASSWORD setelah bootstrap. Volume `campus-db` menyimpan data; jangan memakai `docker compose down -v` pada layanan yang berisi data penting.

### Migrasi dari prototipe lama

Versi awal memakai `ddl-auto=update` dan tabel akun tanpa riwayat Flyway. Jangan langsung memakai database lama tanpa backup.

- Pilihan paling sederhana: buat database baru dan migrasikan akun secara terkontrol setelah membandingkan skema.
- Jika hanya tabel `pengguna` dan `pelapor` dari prototipe yang ada, tinjau kesesuaiannya dengan `V1__accounts.sql`, buat backup dan uji restore, lalu baseline versi 1 secara eksplisit pada salinan database menggunakan Flyway sebelum menjalankan V2.
- Tidak ada automatic baseline agar database berisi data tidak diam-diam dianggap cocok.
- Akun lama yang aktif harus diaudit terhadap aturan mahasiswa UNS. Konfigurasi domain membatasi pendaftaran baru; tidak menghapus atau menonaktifkan akun lama.

## Penerimaan sebelum dibuka ke kampus

- Dua mahasiswa dengan akun berbeda berhasil membuat laporan, mendapat kecocokan, dan menyelesaikan klaim melalui akun petugas.
- Petugas dapat menolak dengan alasan, dan kedua laporan terbuka lagi.
- Pengguna lain tidak dapat melihat bukti, ciri rahasia, maupun kontak sebelum berhak.
- Nama gedung, lokasi penitipan, jam layanan, dan petugas telah disepakati.
- HTTPS, database produksi, pemantauan error, prosedur pemulihan akun, backup/restore, serta retensi data telah disiapkan.
- Uji melalui ponsel kampus dan lakukan uji beban sesuai jumlah pengguna. Target performa PRD belum dinyatakan tercapai tanpa pengukuran.

## Perbedaan dari PRD dan batas versi ini

PRD awal juga memuat rancangan Laravel dan kebutuhan penilaian basis data. Implementasi ini mempertahankan Spring Boot yang sudah ada. Laporan hilang/temuan memakai satu tabel dengan jenis; saran, notifikasi, dan audit dibuat dalam transaksi service Java, bukan stored procedure/trigger. Kode laporan/klaim memakai prefix + ID, bukan tanggal + nomor harian. Skor mengikuti Kode 3.5–3.7 laporan PBO: kategori 2, gedung 1, kata nama barang 2, dan selisih maksimal tujuh hari 1. Ambang default 50% berarti 3 dari 6.

Belum tersedia: SSO atau email verifikasi otomatis, reset kata sandi mandiri, perubahan profil/kata sandi, lampiran foto bukti klaim, penerimaan fisik barang di pos sebagai status terpisah, pengajuan ulang pasangan klaim oleh petugas, ekspor CSV, grafik bulanan, pengingat kedaluwarsa, serta retensi otomatis. Foto bukti dapat ditunjukkan langsung kepada petugas; bukti tertulis tersedia di aplikasi. Penghapusan master dilakukan dengan nonaktif agar referensi riwayat terjaga.

Notifikasi hanya dalam aplikasi. Log mencatat pelaku, tindakan, waktu, dan tujuan; belum merekam IP/login atau histori setiap nilai kolom. Deployment publik, uji beban, serta jadwal backup nyata memerlukan server dan keputusan operasional dari pengelola kampus.
