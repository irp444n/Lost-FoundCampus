# Menjalankan web dan mengelola data dengan HeidiSQL

## Komputer proyek UNS

1. Buka Laragon dan nyalakan MySQL. Jika MySQL sudah aktif, lanjut ke langkah berikutnya.
2. Klik dua kali **Jalankan-CampusFound** di folder **Hackaton UNS**. Buka [CampusFound](http://localhost:8080/). Mahasiswa mendaftar dengan email `@student.uns.ac.id`, lalu langsung bisa masuk. Petugas memeriksa klaim barang.
3. Buka **Database** dari Laragon atau jalankan `D:\laragon\bin\heidisql\heidisql.exe`. Pada pengelola sesi HeidiSQL, pilih **New**, tipe **MariaDB or MySQL (TCP/IP)**, host **127.0.0.1**, port **3306**. Pilih kredensial pengelola MySQL Laragon yang biasa digunakan pada komputer tersebut, lalu **Open**. Akun MySQL dan akun mahasiswa/petugas web mempunyai fungsi dan kata sandi sendiri.
4. Di panel kiri pilih **campusfound** untuk data web atau **campus_rps_lab** untuk latihan. Klik tabel, lalu tab **Data** untuk melihat baris. Tekan F5 jika objek yang baru dibuat belum muncul. Untuk menjalankan SQL, buka tab **Query**, jalankan satu contoh dengan F9, dan periksa hasil di bawah editor.

Web final mendengarkan pada komputer lokal. Untuk melihat tata letak HP dari laptop, buka mode perangkat di browser. Untuk demo dari HP fisik melalui Wi-Fi privat, sambungkan laptop dan HP ke jaringan yang sama. Dari PowerShell di folder aplikasi, isi `$env:SERVER_ADDRESS` dengan IPv4 Wi-Fi laptop yang ditampilkan oleh `ipconfig`, lalu jalankan `.\laragon\Jalankan-Web.bat -PortWeb 8081`. Buka `http://IP-LAPTOP:8081` di HP dan ganti IP-LAPTOP dengan alamat tadi. Untuk demo, gunakan data latihan; akses masuk ke port web bergantung pada pengaturan firewall jaringan privat. MySQL tetap diakses web melalui loopback. Untuk layanan kampus gunakan petunjuk HTTPS pada [panduan deployment](../README.md).

## Melacak satu laporan dari web

Buat laporan kehilangan lewat web, simpan, lalu buka **Riwayat saya**. Jalankan query berikut di HeidiSQL. Cocokkan judul, lokasi, dan status dengan halaman riwayat.

```sql
SELECT r.id, r.title AS barang, lokasi.name AS lokasi, r.status, r.created_at
FROM campusfound.report AS r
JOIN campusfound.master_option AS lokasi ON lokasi.id = r.location_id
ORDER BY r.id DESC
LIMIT 20;
```

| Yang ingin dilihat | Tabel di campusfound | Cara mengelola |
|---|---|---|
| Akun mahasiswa dan jenis pengguna | pengguna, pelapor | Kelola akses dari **Panel petugas → Pengguna**. Untuk pemeriksaan SQL pilih kolom yang diperlukan, misalnya nama, role, status_akun. |
| Daftar kategori dan lokasi | master_option | Buka menu kategori/lokasi di panel petugas. Nilai kind membedakan kategori dan lokasi. |
| Kehilangan, temuan, dan foto | report, report_photo | Form laporan menangani validasi dan foto. Kolom kind berisi LOST atau FOUND. |
| Pasangan laporan dan klaim | match_suggestion, claim | Petugas menyetujui atau menolak lewat detail klaim agar kedua laporan ikut diperbarui dalam satu transaksi. |
| Chat kecocokan | ruang_diskusi, pesan_diskusi | Ruang menghubungkan lost_id dan found_id. Kedua pelapor dapat berdiskusi sejak muncul saran kecocokan melalui **Chat barang**. |
| Penilaian pengguna dan pemberitahuan | penilaian_pengguna, notification | Rating 1–5 diberikan kedua pihak setelah serah terima. pemberi_id dan penerima_id menunjuk pengguna terkait. |
| Riwayat versi sebelumnya | pesan_klaim, rating | Percakapan klaim serta penilaian layanan lama tetap disimpan; rating lama tidak dihitung sebagai reputasi pengguna. |
| Riwayat tindakan dan versi struktur | activity, flyway_schema_history | Periksa catatan tindakan atau migrasi yang berhasil. Perubahan struktur web dibuat melalui migrasi berurutan. |

Untuk mencoba INSERT, UPDATE, DELETE, GRANT, dan ROLLBACK, pakai [database latihan RPS](../basis-data/README.md). Akun aplikasi mempunyai hak hanya di database aplikasi. Saat menggunakan akun pengelola di HeidiSQL, periksa database yang dipilih sebelum menjalankan perintah.

## Cadangan dan pemulihan

1. Di panel kiri klik kanan database yang ingin dicadangkan, pilih **Export database as SQL**. Centang tabelnya, pilih pembuatan struktur tabel dan data **INSERT**, lalu ekspor ke **satu file SQL**. Sertakan foto yang tersimpan di tabel report_photo. Untuk lab, sertakan view, function, procedure, dan trigger. Simpan cadangan operasional di folder pribadi di luar repositori karena isinya mencakup data pengguna.
2. Untuk uji pemulihan, siapkan database baru dan kosong. Ekspor untuk latihan pemulihan tanpa perintah membuat/menghapus database sumber. Periksa isi file untuk memastikan perintah USE atau nama database berkualifikasi mengarah ke tujuan yang benar sebelum menjalankan impor.
3. Pilih database tujuan di HeidiSQL, muat file melalui **File → Load SQL file** lalu jalankan. Bandingkan jumlah baris report, claim, dan report_photo dengan sumber. Untuk lab jalankan kembali procedure pencarian, function selisih hari, dan periksa SHOW TRIGGERS. Objek SQL yang memiliki DEFINER membutuhkan akun dan hak yang sesuai di server tujuan.

## Memasang pada komputer lain

1. Pasang JDK 21 dan Laragon dengan MySQL 8.4. Nyalakan MySQL. Port bawaan di panduan ini adalah 3306.
2. Hubungkan HeidiSQL sebagai pengelola MySQL. Buka dan jalankan [01-siapkan-mysql.sql](01-siapkan-mysql.sql). Pada pemasangan baru, simpan kata sandi acak yang ditampilkan untuk akun campusfound_app. Skrip tersebut memakai sintaks MySQL 8.4.
3. Jalankan perintah berikut dari folder aplikasi yang berisi pom.xml. Maven mengunduh kebutuhan proyek pada build pertama. Masukkan kata sandi MySQL saat diminta. Opsi BuatPetugas digunakan saat menyiapkan petugas web pertama.

   ```powershell
   .\laragon\Jalankan-Web.bat -PortWeb 8080 -SimpanKoneksi -BuatPetugas
   ```

4. Untuk pemakaian berikutnya jalankan `.\laragon\Jalankan-Web.bat -PortWeb 8080`. File konfigurasi koneksi disimpan terenkripsi untuk pengguna Windows saat ini. Biarkan jendela berjalan selama aplikasi digunakan. Bila port 8080 dipakai aplikasi lain, pilih 8081 dan buka URL dengan port tersebut. Profil laragon membuat tabel melalui Flyway pada startup pertama.
5. Jika muncul kesalahan akses database, periksa port MySQL, nama akun, dan hak pada skema campusfound. Jalankan lagi dengan -SimpanKoneksi untuk memperbarui kata sandi tersimpan. Jika browser gagal terhubung setelah restart Windows, nyalakan MySQL lalu jalankan kembali web.

Referensi penggunaan menu dan pengelola sesi tersedia di [bantuan HeidiSQL](https://www.heidisql.com/help.php) dan [dokumentasi Laragon](https://laragon.org/docs).
