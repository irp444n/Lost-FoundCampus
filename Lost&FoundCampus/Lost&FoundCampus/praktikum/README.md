# CampusFound untuk praktikum UNS

Mode konsol mengikuti Bab III Laporan PBO. Skema SQL mengikuti Bab III Laporan Basis Data. Keduanya dapat dipresentasikan dari folder proyek yang sudah terbuka di VS Code.

## Demo Swing dan multithreading

Untuk pertemuan 12, buat akun pelapor serta laporan contoh lewat konsol di bawah. Catat ID dari **Riwayat**, lalu keluar dari konsol agar jurnal dapat dibuka oleh Swing. Klik **Jalankan-Swing.bat**, masuk memakai akun praktikum yang sama, masukkan ID tersebut dan tekan **Cari Status**. Tekan **Reset** untuk mengosongkan formulir. Login berjalan melalui SwingWorker, sedangkan pembaruan komponen dijalankan pada Event Dispatch Thread. Akun web MySQL digunakan di web. Untuk demo desktop, konsol dan Swing membaca jurnal yang sama.

Untuk pertemuan 11, klik **Demo-Thread.bat**. Dua thread melaporkan barang yang sama sebagai kehilangan dan temuan. CountDownLatch mengizinkan kedua pekerja mulai, synchronized pada lapor() melindungi pembentukan pasangan, dan join() menunggu keduanya selesai. Program membuka kembali jurnal simulasi dan memeriksa bahwa hanya ada satu klaim. Urutan nomor LH dan LT dapat berbeda antarpercobaan.

## Menjalankan konsol

Gunakan JDK 21 atau lebih baru. Untuk pertama kali, buka **Buat-Petugas-Konsol.bat** di folder ini. Isi nama, email, NIP dan kata sandi petugas. Untuk sesi berikutnya, buka **Jalankan-Konsol.bat**. Kedua pintasan memakai pustaka standar Java, mengompilasi untuk Java 21 dan menjalankan `com.lostfound.Main` dengan assertion aktif. Dari terminal PowerShell di folder yang berisi pom.xml, perintah yang setara adalah `.\praktikum\konsol.ps1 -Petugas` atau `.\praktikum\konsol.ps1`.

1. Daftarkan dua pelapor dengan alamat berbeda pada domain student.uns.ac.id.
2. Masuk sebagai petugas. Pilihan 1 menunjukkan ID pelapor dan NIM. Akun pelapor sudah aktif sejak pendaftaran.
3. Dengan akun pertama, pilih **Lapor hilang**. Dengan akun kedua, pilih **Lapor temuan**. Masukkan kategori dan lokasi yang ditampilkan, misalnya KT01 dan LK01.
4. Buka **Riwayat** untuk melihat kode klaim dan notifikasi. Pemilik memasukkan bukti melalui menu **Bukti klaim**. Petugas membaca bukti melalui daftar klaim.
5. Petugas menyetujui atau menolak setelah bukti tersedia. Penolakan membuka kembali laporan untuk pasangan lain. Setelah penyerahan fisik, pilih **Serah terima**.
6. Pemilik memberi rating 1–5 sekali untuk klaim selesai. Keluar dan buka kembali konsol untuk melihat riwayat yang tersimpan.

Data praktikum tersimpan di `data/praktikum/riwayat.log`. Implementasi menggunakan satu jurnal teks dengan pemisah | agar perubahan laporan, klaim, dan notifikasi tersimpan bersama. Jurnal memuat data akun dan bukti privat sehingga hanya cocok untuk data latihan di komputer pribadi. Konsol dan web memiliki akun dan penyimpanan yang terpisah.

## Pemetaan ke laporan sementara

| Bagian laporan | Implementasi yang dapat ditunjukkan |
|---|---|
| PBO, pewarisan dan polimorfisme | Pelapor dan Admin mewarisi Pengguna. Main memanggil tampilkanMenu melalui referensi Pengguna. |
| PBO, kelas abstrak dan interface | LaporanHilang dan LaporanTemuan mewarisi Laporan. Pengguna menerapkan DapatLogin. Laporan dan Klaim menerapkan DapatDiringkas. |
| PBO, objek dan relasi | Laporan memegang Barang dan Lokasi. Barang merujuk Kategori. Klaim menghubungkan satu kehilangan dengan satu temuan. Notifikasi menyimpan penerima dan klaim. |
| PBO, Kode 3.5–3.7 | Kategori sama +2, gedung sama +1, kata nama barang dengan minimal tiga karakter yang cocok +2, selisih tanggal maksimal tujuh hari +1. Ambang 3 dari 6. |
| PBO, Kode 3.4 dan 3.8 | Konsol membuat klaim otomatis pada pasangan yang memenuhi ambang. Sistem mencegah pasangan ganda dan mengunci barang sampai keputusan petugas. |
| PBO, berkas | FileHandler menyimpan perubahan melalui penggantian berkas secara atomik. Konsol mengunci folder untuk satu sesi dan membaca jurnal saat dibuka kembali. |
| Basis Data, Bab II dan III | skema.sql memuat sebelas tabel dengan PK, FK, UNIQUE, ENUM dan CHECK sesuai DDL laporan. |

Contoh 60/40 pada Kode 3.27–3.28 disebut sebagai penyederhanaan untuk menjelaskan overriding. Aturan 0–6 dari Kode 3.5–3.7 dipakai untuk transaksi. Sistem menggunakan tanggal kejadian yang diisi pengguna. Jika ada beberapa temuan cocok, konsol memilih skor tertinggi, lalu urutan laporan untuk nilai seri. Petugas tetap memeriksa bukti sebelum menyerahkan barang.

## Menjalankan DDL Basis Data

Buka `skema.sql` di klien MySQL atau MariaDB yang terhubung ke instance praktikum kosong, lalu jalankan keseluruhan file. Script membuat database `lost_and_found_campus`. Gunakan database baru untuk menghindari benturan dengan tabel yang telah ada.

Tabelnya adalah pengguna, pelapor, admin, kategori, lokasi, barang, laporan_hilang, laporan_temuan, klaim, notifikasi, dan rating. Satu pasangan laporan unik pada klaim. Satu klaim memiliki paling banyak satu rating dengan skor 1–5. Sesuai batas Bab III, berkas ini hanya memuat pembuatan database, tabel dan constraint. Topik DQL lanjutan, prosedur, fungsi, trigger dan TCL dapat ditambahkan ketika materi kuliah sudah ditetapkan.

## Hubungan dengan aplikasi web

Web memakai kelas Spring Boot, migrasi dan penyimpanan yang sudah ada. Web dan konsol memakai aturan skor yang sama. Saat versi web diperbarui, saran lama dihitung kembali sekali tanpa mengirim ulang notifikasi. Pada web, tanggal temuan juga harus sama atau lebih baru dari kehilangan, dan kecocokan membuka **saran**. Pemilik memilih saran dan mengajukan bukti sebelum klaim dibuat. Kedua mode menyediakan rating setelah serah terima.

DDL praktikum mengikuti struktur fisik laporan. Database operasional web masih menggunakan tabel report untuk dua jenis laporan, master_option untuk kategori/lokasi, serta tabel foto dan audit tambahan. Jangan menjalankan skema.sql sebagai migrasi web. Status Pending/Disetujui/Ditolak di DDL menyatakan keputusan verifikasi, sedangkan aplikasi juga mencatat selesainya serah terima.

Versi ini memetakan perilaku inti laporan sementara, dengan beberapa penyesuaian. Penyimpanan konsol memakai satu jurnal, akun mahasiswa langsung aktif saat terdaftar, dan data untuk foto barang diunggah lewat web. Materi lanjutan dan keputusan yang belum final tetap dapat ditambahkan tanpa mengubah laporan sumber.
