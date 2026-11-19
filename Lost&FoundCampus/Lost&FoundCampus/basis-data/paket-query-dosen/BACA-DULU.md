# Query CampusFound untuk pembelajaran dan presentasi

Paket ini menyertakan proses pembentukan database, data contoh, dan query yang bisa dijalankan. Database operasional web bernama `campusfound`. Seluruh latihan memakai `campus_sql_demo`, kecuali berkas 07 yang hanya membaca struktur database web.

## Jawaban yang dapat disampaikan kepada dosen

> Struktur database proyek disimpan dalam skrip SQL migrasi V1 sampai V8. Di dalamnya terdapat CREATE TABLE, definisi primary key dan foreign key, constraint, indeks, serta INSERT data master. Ketika aplikasi dijalankan, Flyway menjalankan migrasi yang belum diterapkan dan mencatat versinya. Jadi tabel tetap dibentuk dari query SQL yang dapat diperiksa. Untuk data dari form, aplikasi menjalankan INSERT atau UPDATE melalui JPA/Hibernate dan, pada beberapa fitur seperti chat serta rating, melalui JDBC. Saya membawa skrip sumber dan contoh SQL manual untuk memperagakan prosesnya di HeidiSQL.

Sampaikan penjelasan ini setelah memahami dan mencoba query-nya. Jika ditanya proses pengerjaan atau penggunaan bantuan, ceritakan proses sebenarnya; jangan mengaku sudah menulis atau menguji sendiri bagian yang belum kamu kerjakan.

## Urutan menjalankan di HeidiSQL

1. Nyalakan MySQL Laragon dan buka koneksinya di HeidiSQL.
2. Buka `01-struktur-web.sql`. Jalankan **sekali** untuk membuat database demo baru. Jika `campus_sql_demo` sudah ada, hentikan: lanjutkan dari tahap yang belum dijalankan atau gunakan nama database demo baru secara konsisten pada berkas 01–06. Jangan mengganti namanya menjadi `campusfound`.
3. Jalankan seluruh `02-insert-data-contoh.sql` **sekali dalam satu tab/koneksi**. Variabel `@pemilik`, `@hilang`, dan lainnya dipakai untuk membawa ID hasil INSERT ke query berikutnya. Hentikan jika ada error; gunakan `ROLLBACK;` untuk membatalkan transaksi yang belum selesai.
4. Buka `03-select-join-update-delete.sql`. Untuk presentasi, pilih satu blok query, jalankan, lalu jelaskan hasilnya. Jalankan setiap blok transaksi lengkap dalam koneksi yang sama.
5. Untuk materi lanjutan, jalankan `04-view-function-procedure-trigger.sql`, kemudian `05-query-lanjutan.sql`.
6. `06-hak-akses.sql` memerlukan hak pengelola MySQL. Pastikan akun `sql_demo_pembaca@localhost` belum ada, lalu jalankan urut CREATE USER, GRANT, SHOW GRANTS, REVOKE, SHOW GRANTS, dan DROP USER. Akun latihan dikunci sehingga tidak menyediakan akun login baru. Hentikan jika CREATE USER gagal.
7. Untuk membuktikan struktur web yang sedang dipakai, jalankan `07-bukti-struktur-database-web.sql`. Berkas ini hanya membaca metadata.

## Isi paket dan hasil yang dijelaskan

| Berkas | Materi dan hasil |
|---|---|
| 01-struktur-web.sql | CREATE DATABASE, 15 tabel aplikasi, PRIMARY KEY, FOREIGN KEY, UNIQUE, CHECK, CREATE INDEX, dan INSERT master. Isi V1–V8 digabung dengan penanda nama sumber. |
| 02-insert-data-contoh.sql | 3 pengguna, 2 profil pelapor, 3 laporan, 1 klaim selesai, 1 ruang chat, 2 pesan, dan 2 rating. Ada INSERT, perubahan status lewat UPDATE, serta COMMIT. |
| 03-select-join-update-delete.sql | SELECT, WHERE, JOIN, subquery, COUNT, AVG, GROUP BY, UPDATE, DELETE, SAVEPOINT, ROLLBACK, COMMIT, SHOW CREATE TABLE, EXPLAIN, serta CREATE/ALTER/DROP tabel sementara. |
| 04-view-function-procedure-trigger.sql | Objek tambahan khusus praktikum: view, function, procedure, tabel audit, dan trigger. Bukan objek yang digunakan oleh web operasional. |
| 05-query-lanjutan.sql | Pencarian menghasilkan Kunci loker contoh; function menghasilkan 3 hari. UPDATE memicu audit, lalu ROLLBACK membatalkan perubahan laporan dan audit. |
| 06-hak-akses.sql | Hak SELECT muncul setelah GRANT dan hilang setelah REVOKE. Akun latihan dihapus pada akhir peragaan. |
| 07-bukti-struktur-database-web.sql | SHOW CREATE TABLE menunjukkan struktur fisik saat ini; flyway_schema_history menunjukkan migrasi yang telah dijalankan. |

Data contoh bukan data mahasiswa asli. Penanda password pada INSERT sengaja bukan hash login dan akunnya nonaktif. Pada web, kata sandi di-hash dengan BCrypt. Foto tidak dimasukkan pada contoh SQL; validasi foto penemuan, bukti, akun, hak akses, dan urutan bisnis dijalankan service aplikasi. Menulis SQL langsung ke database tidak otomatis memanggil validasi Java tersebut.

Jangan arahkan aplikasi ke database demo ini. Pembuatan tabel dilakukan manual, sehingga tidak terdapat `flyway_schema_history`. Pada web, tabel metadata itu dibuat/dikelola Flyway. Sesudah berkas 04, demo memiliki satu tabel audit tambahan untuk praktikum.

## Hubungan query dengan fitur

| Fitur | Tabel utama | Operasi |
|---|---|---|
| Registrasi | pengguna, pelapor | INSERT akun/profil; SELECT email/NIM untuk pemeriksaan duplikasi. |
| Lapor kehilangan atau temuan | report, report_photo | INSERT laporan/foto; UPDATE saat edit atau pembatalan. |
| Pencarian barang | report, master_option | SELECT dengan WHERE dan JOIN kategori/lokasi. |
| Saran kecocokan | match_suggestion | INSERT hasil perhitungan aturan pencocokan Java; DELETE saran yang sudah tidak berlaku. |
| Chat | ruang_diskusi, pesan_diskusi | INSERT ruang dan pesan; SELECT riwayat; UNIQUE menjaga satu ruang per pasangan dan mencegah pesan ganda. |
| Klaim dan serah terima | claim, report | INSERT klaim; UPDATE status klaim dan dua laporan dalam transaksi. |
| Rating dua arah | penilaian_pengguna | INSERT rating; AVG dan COUNT dihitung per penerima. |
| Pemberitahuan dan audit web | notification, activity | INSERT notifikasi/tindakan; UPDATE status baca. |

`rating` dan `pesan_klaim` tetap ada untuk riwayat versi lama. Rating antarpengguna yang terbaru disimpan di `penilaian_pengguna`, bukan `rating`.

## Pertanyaan yang perlu dikuasai

**Mengapa tabel pengguna dibuat sebelum report?** `report.owner_id` merupakan foreign key menuju `pengguna.id_pengguna`. Tabel induk harus ada saat foreign key dibuat, dan ID pengguna yang dirujuk harus ada sebelum laporan dimasukkan.

**Apa perbedaan PRIMARY KEY, FOREIGN KEY, UNIQUE, dan CHECK?** Primary key mengidentifikasi satu baris; foreign key menjaga referensi ke baris terkait; unique mencegah nilai atau pasangan nilai yang sama; check membatasi nilai yang boleh disimpan. Contoh nyata: ID pengguna, owner_id, email unik, dan skor rating 1–5.

**Mengapa claim punya lost_id dan found_id yang sama-sama menuju report?** Satu klaim menghubungkan dua laporan dengan peran berbeda. SQL JOIN memakai alias berbeda untuk membaca keduanya. Foreign key memastikan ID laporan ada; service Java memastikan lost_id berjenis LOST dan found_id berjenis FOUND serta dimiliki pihak yang tepat.

**Mengapa perlu JOIN?** Nama pelapor dan nama lokasi disimpan di tabel masing-masing. report menyimpan ID penghubung. JOIN menggabungkan informasi itu tanpa menyalin nama pada setiap laporan.

**Apa perbedaan DELETE, DROP, dan UPDATE?** DELETE menghapus baris yang memenuhi kondisi; DROP menghapus objek database seperti tabel; UPDATE mengubah nilai pada baris. Contoh DELETE pada berkas 03 hanya menyentuh kategori sementara yang baru dibuat.

**Apa gunanya COMMIT dan ROLLBACK?** COMMIT menyimpan perubahan transaksi, ROLLBACK membatalkannya. Demonstrasi ini memakai tabel InnoDB. Jangan menganggap CREATE TABLE atau perubahan struktur MySQL dapat dibatalkan seperti UPDATE; DDL dapat menyebabkan implicit commit.

**Mengapa rating tidak bisa dua kali pada satu klaim?** Ada UNIQUE(klaim_id,pemberi_id). Aplikasi juga memastikan klaim telah selesai dan pemberi/penerima merupakan dua pihak yang terkait. Constraint database saja tidak memeriksa seluruh aturan bisnis tersebut.

**Apakah Hibernate yang membuat tabel?** Pada konfigurasi proyek ini, `spring.jpa.hibernate.ddl-auto=validate`. Hibernate memvalidasi kesesuaian entity dan tabel. Pembuatan struktur dilakukan SQL migrasi yang dijalankan Flyway.

**Apakah MySQL, Laragon, dan HeidiSQL sama?** MySQL adalah DBMS yang menyimpan dan mengolah data; Laragon menyediakan lingkungan lokal untuk menjalankannya; HeidiSQL merupakan klien untuk membuka koneksi, melihat tabel, dan menjalankan query.

**Apakah semua objek SQL pada paket ini digunakan web?** Tidak. Tabel pada 01 berasal dari struktur web. View/function/procedure/trigger pada 04 merupakan materi praktikum terpisah. Jangan menyebut aplikasi memanggil procedure atau trigger tersebut jika tidak ada pemanggilannya pada kode aplikasi.

**Mengapa berbeda dengan EER 11 entitas pada laporan?** Implementasi fisik web menggabungkan kehilangan dan temuan pada report lewat kind, serta kategori/lokasi pada master_option. Atribut barang ada pada report; profil ada pada pelapor dan role ada pada pengguna. Foto, saran kecocokan, chat, dan rating menambah tabel pendukung. Diagram akademik dan model fisik web perlu ditunjukkan sebagai dua pemetaan yang berbeda, bukan diklaim persis sama.

## Urutan penjelasan singkat saat presentasi

Tunjukkan satu CREATE TABLE pengguna dan foreign key pada report. Jalankan INSERT data contoh, lalu SELECT JOIN laporan/pelapor/lokasi. Tunjukkan UPDATE yang dibatalkan lewat ROLLBACK, kemudian rating 5 dan 4 beserta AVG-nya. Terakhir, buka SHOW CREATE TABLE dan riwayat migrasi database web untuk menghubungkan contoh SQL dengan aplikasi yang digunakan.

Sumber asli tersedia di `src/main/resources/db/migration/`. Penyimpanan laporan melalui JPA ada di `ReportService.java`; query chat dan rating melalui JDBC ada di `RuangDiskusi.java` serta `RatingService.java`. Skrip contoh ini membantu belajar SQL, bukan rekaman persis seluruh SQL yang dihasilkan ORM saat aplikasi berjalan.

## Hasil pemeriksaan paket · 19 November 2026

Berkas 01–06 berhasil dijalankan berurutan pada MySQL Laragon 8.4.3 dengan nama skema/akun QA sementara. Jumlah data akhir sesuai tabel di atas; rata-rata pemilik 4.00 dan penemu 5.00; satu laporan tetap OPEN, dua COMPLETED; ROLLBACK meninggalkan nol audit dan nol kategori sementara. GRANT/REVOKE selesai dan akun peraga dihapus. Berkas 07 berhasil membaca struktur database web. Skema dan akun QA dibersihkan; database operasional tidak diubah oleh pengujian.
