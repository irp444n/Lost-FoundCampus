# Presentasi Lost and Found Campus

**Kasus yang diselesaikan.** Mahasiswa UNS yang kehilangan barang dan mahasiswa yang menemukan barang dapat melapor di satu tempat. Pencocokan memberi petunjuk awal. Sebelum barang diserahkan, petugas memeriksa bukti kepemilikan. Keputusan, percakapan, dan serah terima dapat ditelusuri melalui riwayat klaim.

## Demonstrasi web

1. Siapkan dua akun mahasiswa dan satu akun petugas. Gunakan profil browser berbeda agar sesi tetap terpisah. Catat akun mana yang menjadi pemilik dan penemu.
2. Pemilik melaporkan kehilangan kunci di Perpustakaan. Penemu melaporkan penemuan kunci dengan nama, kategori, lokasi, dan tanggal yang berdekatan. Sertakan foto dan ciri yang hanya diketahui penemu. Pilih tanggal penemuan pada atau sesudah tanggal hilang.
3. Buka notifikasi dan detail temuan dari akun pemilik. Ajukan klaim dengan bukti tertulis. Perlihatkan halaman publik, halaman petugas, dan halaman pemilik untuk menunjukkan batas akses.
4. Petugas membuka antrean klaim dan menyetujui bukti. Pemilik dan penemu menyepakati serah terima lewat percakapan pada halaman klaim. Penerima membuka notifikasi untuk membaca balasan. Petugas mencatat nama penerima, lalu pemilik memberi nilai layanan.
5. Tampilkan record yang sesuai di HeidiSQL. Hubungkan perubahan status di layar dengan dua laporan, satu klaim, dan waktu penyelesaiannya. Gunakan database latihan untuk memperagakan manipulasi data dan pengaturan izin.

## Keterkaitan dengan RPS PBO

| Pertemuan | Bukti yang dapat diperlihatkan |
|---|---|
| 1 dan 7 · Ruang lingkup dan proposal | Jelaskan masalah kampus, tiga peran dalam contoh, kebutuhan pelaporan dan verifikasi, lalu hubungkan dengan rancangan kelas. Proposal dan presentasi merupakan hasil kerja tim. |
| 2–3 · Dasar Java | Constructor Pelapor membentuk objek pelapor; Laporan menyimpan referensi ke Barang dan Lokasi. Tunjukkan variabel dan pengulangan pada pencocokan serta konstanta pada kode layanan. |
| 4–6 · Validasi, struktur data dan I/O | AturanCocok mengolah String, memakai array hasil split dan assertion untuk rentang skor. SistemLostFound menyimpan koleksi laporan. FileHandler membaca dan menyimpan jurnal, sementara menu menangani masukan salah. |
| 9–10 · Pewarisan dan polimorfisme | Pelapor dan Admin mewarisi Pengguna. LaporanHilang dan LaporanTemuan mengimplementasikan perilaku Laporan. DapatDiringkas mendefinisikan kontrak ringkasan. Telusuri pemanggilan method melalui referensi kelas induk. |
| 11 · Multithreading | Jalankan Demo-Thread.bat. Dua pelapor mengirim laporan secara paralel. Bandingkan dua baris yang tersimpan dengan satu klaim yang terbentuk. Pada web, tes klaim bersamaan juga memeriksa penguncian di database. |
| 12 · GUI dan event handling | Jalankan Jalankan-Swing.bat. Tunjukkan JTextField → JButton → ActionListener → status. Uji ID yang benar, ID pelapor lain, ID kosong, dan Reset. |
| 13–15 · Pengujian, finalisasi dan presentasi | Perlihatkan satu hasil yang berhasil dan satu akses yang ditolak. Jelaskan transaksi yang menjaga perubahan status kedua laporan tetap konsisten. Gunakan hasil pengujian per lingkungan pada VERIFICATION.md. |

Pertemuan 8 dan 16 merupakan ujian tersendiri dalam RPS. Program menyediakan bahan demonstrasi dan diskusi. Penilaian proposal, unjuk kerja, dan penguasaan individu dilakukan oleh dosen.

## Keterkaitan dengan RPS Basis Data

| Pertemuan | Bukti yang dapat diperlihatkan |
|---|---|
| 1–2 · DBMS dan arsitektur | Browser mengirim permintaan ke Java Spring Boot. JDBC menghubungkan aplikasi ke MySQL Laragon; HeidiSQL menjadi klien untuk membaca tabel dan menjalankan SQL. Bandingkan dengan H2 tertanam yang dipakai untuk uji terisolasi. |
| 3–8 · ER, EER, mapping dan implementasi | Ikuti satu relasi dari diagram ke foreign key dan JOIN. Jelaskan 11 entitas akademik dan pemetaan model web. Periksa definisi tabel di HeidiSQL. |
| 10–11 · FD dan normalisasi | Mulai dari data pelaporan dengan foto berulang. Tunjukkan ketergantungan parsial/transitif dan dekomposisi laporan, pengguna, lokasi, dan foto. |
| 12 · Aljabar dan kalkulus relasional | Rumuskan pertanyaan barang hilang yang terbuka di Perpustakaan; bandingkan bentuk formal dengan hasil SQL. |
| 13–16 · SQL dan presentasi proyek | Tunjukkan DDL, INSERT/UPDATE/DELETE, JOIN, view, function, procedure, indeks dan EXPLAIN. Uji trigger dengan transaksi yang dibatalkan, lalu peragakan GRANT dan REVOKE pada akun pembaca lab. |

Pertemuan 9 Basis Data adalah UTS. Untuk langkah klik, SQL, dan keluaran contoh gunakan [panduan HeidiSQL](laragon/README.md) dan [praktikum Basis Data](basis-data/README.md). Untuk menjalankan desktop dan thread gunakan [panduan PBO](praktikum/README.md).
