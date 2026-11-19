# Praktikum Basis Data Lost and Found Campus

Untuk melihat query dari awal, gunakan [paket query untuk dosen](paket-query-dosen/BACA-DULU.md): struktur web V1–V8, INSERT data contoh, SELECT/JOIN, UPDATE/DELETE, transaksi, dan objek SQL lanjutan. Paket ini memakai database baru `campus_sql_demo`.

## Membuka demonstrasi yang sudah disiapkan

Di HeidiSQL, buka koneksi MySQL Laragon, pilih **campus_rps_lab**, lalu buka tab **Query**. Pada komputer proyek, data contoh dan objek latihan sudah terpasang. Jalankan perintah berikut. Hasilnya satu laporan kehilangan bernama **Kunci loker contoh** di Perpustakaan.

```sql
USE campus_rps_lab;
CALL cari_laporan_lokasi('LOST', 'Perpustakaan');
```

Untuk mengulang semua demonstrasi data, jalankan seluruh [03-data-dan-query.sql](03-data-dan-query.sql) dalam satu koneksi. Catat hasil SELECT sebelum dan sesudah setiap transaksi.

## Menyiapkan lab di komputer lain

Gunakan sesi administrator MySQL 8.4 di HeidiSQL. Jalankan [01-buat-lab.sql](01-buat-lab.sql) untuk membuat database latihan baru. Pilih **campus_rps_lab**, kemudian jalankan berkas pada [folder migrasi](../src/main/resources/db/migration/) mulai dari V1 hingga V8, berurutan dan masing-masing sekali. Di lab ini tabel dibuat langsung dari SQL sebagai latihan DDL. Pada database operasional web, Flyway yang menjalankan migrasi.

1. Jalankan [02-objek-lab.sql](02-objek-lab.sql) untuk membuat view laporan terbuka, function, procedure, tabel audit latihan, dan trigger.
2. Jalankan [03-data-dan-query.sql](03-data-dan-query.sql) untuk mengisi data sintetis, mencari barang, melihat indeks, dan mempraktikkan transaksi.
3. Untuk DCL gunakan [04-hak-akses.sql](04-hak-akses.sql) sebagai pengelola. Pastikan akun peraga rps_pembaca_campusfound@localhost belum ada sebelum menjalankannya. Jalankan langkah CREATE USER, GRANT, SHOW GRANTS, REVOKE, dan DROP USER secara berurutan. Akun latihan dikunci selama peragaan.

## ER, EER, dan pemetaan relasional

[Diagram EER laporan](EER-CampusFound.svg) memakai spesialisasi Pengguna menjadi Pelapor dan Admin. [Skema akademik](../praktikum/skema.sql) memetakan 11 entitas ke tabel. Kunci primer subtipe juga menjadi kunci asing menuju pengguna. Setiap laporan menunjuk satu barang dan satu lokasi. Klaim menghubungkan laporan hilang dan laporan temuan. Dalam presentasi, ikuti satu barang dari pelapor, ke laporan, hingga klaim dan penilaiannya.

Pada implementasi web, role pada pengguna menandai hak akses, tabel pelapor menyimpan profil, dan report menyimpan dua jenis laporan melalui kolom kind. Nama serta ciri barang tersimpan bersama laporan. master_option menyimpan pilihan kategori dan lokasi. Dua foreign key di claim menunjuk ke report untuk kehilangan dan temuan. Service memeriksa bahwa jenis laporan sesuai pada kedua sisi. Tabel tambahan mendukung foto, saran, notifikasi dan pesan. Gunakan model fisik yang sesuai ketika menulis query.

## Functional dependency dan normalisasi

Mulai dari catatan pelaporan yang mencampur ID laporan, data pelapor, nama lokasi dan beberapa foto. Satu sel berisi beberapa foto membuat pencarian dan pembaruan foto sulit. Pada 1NF, pisahkan setiap foto menjadi satu baris; bila memakai kunci gabungan (id_laporan, nomor_foto), judul dan lokasi bergantung hanya pada id_laporan. Pisahkan fakta laporan dan fakta foto untuk menghilangkan ketergantungan parsial tersebut (2NF). Nama pengguna dan nama lokasi juga bergantung pada ID masing-masing. Simpan keduanya pada tabel tersendiri agar perubahan nama lokasi cukup dilakukan pada satu baris (3NF).

| Relasi pada web | Contoh ketergantungan fungsional | Penghubung |
|---|---|---|
| pengguna | id_pengguna → email, nama, role, status_akun. Email juga unik. | report.owner_id menunjuk pengguna. |
| master_option | id → kind, name, active. Pasangan (kind, name) unik. | category_id dan location_id menunjuk pilihan master. |
| report | id → owner_id, title, location_id, occurred_at, status | Nama pemilik dan lokasi diperoleh dengan JOIN. |
| report_photo | id → report_id, data | Satu laporan dapat mempunyai beberapa foto. |
| claim | id → lost_id, found_id, status. Pasangan (lost_id, found_id) unik. | Satu pasangan mempunyai satu klaim. |

## Pertanyaan yang sama dalam tiga bentuk

**Barang hilang apa yang laporannya masih terbuka di Perpustakaan?** Gunakan R = report dan L = master_option. ID ikut diproyeksikan agar dua barang dengan nama sama tetap dapat dibedakan.

- Aljabar relasional: π<sub>R.id, R.title</sub>(σ<sub>R.kind='LOST' ∧ R.status='OPEN' ∧ L.kind='LOCATION' ∧ L.name='Perpustakaan'</sub>(R ⋈<sub>R.location_id=L.id</sub> L)).
- Kalkulus relasional tuple: { ⟨r.id, r.title⟩ | R(r) ∧ r.kind='LOST' ∧ r.status='OPEN' ∧ ∃l (L(l) ∧ l.id=r.location_id ∧ l.kind='LOCATION' ∧ l.name='Perpustakaan') }.
- SQL: jalankan SELECT pertama setelah COMMIT di [03-data-dan-query.sql](03-data-dan-query.sql). Bandingkan ID dan nama barang dengan hasil procedure.

## Bukti yang ditunjukkan saat presentasi

| Materi | Langkah demonstrasi | Hasil yang diamati |
|---|---|---|
| DDL, DML, DQL | Tunjukkan CREATE TABLE, masukkan barang contoh, baca hasil JOIN. | Baris kehilangan terhubung ke lokasi dan kategori. |
| View, procedure, function | Buka v_laporan_terbuka, panggil cari_laporan_lokasi, hitung selisih 12–15 Januari. | Pencarian menampilkan barang contoh dan function menghasilkan 3. |
| Indexing | Jalankan SHOW INDEX dan EXPLAIN pada pencarian. | Bandingkan possible_keys dan key. Pada lab kecil optimizer dapat memilih indeks kategori. |
| Trigger dan TCL | Ubah OPEN ke CANCELLED di dalam transaksi, baca audit, lalu ROLLBACK. | Selama transaksi ada catatan perubahan. Sesudah rollback, status kembali OPEN dan catatan ikut dibatalkan. |
| DELETE dan savepoint | Hapus hanya data contoh sesudah SAVEPOINT, lalu pulihkan dan COMMIT. | Jumlah baris contoh berubah dari 1 ke 0 lalu kembali 1. |
| DCL | Bandingkan dua hasil SHOW GRANTS. | Hak SELECT pada view muncul setelah GRANT dan hilang setelah REVOKE. |

Operasi aplikasi seperti persetujuan klaim dan penulisan notifikasi dikerjakan oleh transaksi Java. Objek peragaan SQL di lab dapat diuji berulang secara terpisah dari akun dan laporan mahasiswa.
