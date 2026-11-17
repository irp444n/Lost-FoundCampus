# CampusFound · Universitas Sebelas Maret

Aplikasi laporan kehilangan dan penemuan barang untuk mahasiswa UNS, menggunakan Java 17+, Spring Boot, Spring Security, Thymeleaf, dan MySQL 8.4.

Kode aplikasi berada di [Lost&FoundCampus/Lost&FoundCampus](Lost%26FoundCampus/Lost%26FoundCampus). Baca [panduan menjalankan dan deployment](Lost%26FoundCampus/Lost%26FoundCampus/README.md).

## Yang tersedia

- Registrasi domain **student.uns.ac.id**, aktivasi identitas oleh petugas, login berbasis BCrypt, logout, pembatasan percobaan, dan proteksi CSRF.
- Laporan kehilangan/penemuan, unggah foto, ubah/batalkan, pencarian dengan filter dan paginasi.
- Saran kecocokan beserta alasan, notifikasi dalam aplikasi, dan riwayat.
- Klaim dengan bukti privat, persetujuan/penolakan petugas, serta pencatatan serah terima.
- Transaksi dan penguncian baris untuk mencegah dua klaim aktif pada barang yang sama.
- Panel petugas untuk kategori/lokasi, aktivasi pengguna, seluruh laporan, dan log aktivitas.
- Tampilan responsif berbahasa Indonesia dengan aset lokal, tanpa dependensi CDN.

## Status

Implementasi alur inti sudah tersedia untuk uji penerimaan kampus. **Belum di-deploy ke server UNS.** Sebelum dibuka ke mahasiswa, tetapkan petugas layanan, verifikasi identitas, domain HTTPS, database, backup, dan kebijakan operasional. Lihat daftar penerimaan dan batas implementasi pada README aplikasi.

Tidak ada akun admin atau kata sandi produksi bawaan. Petugas pertama dibuat melalui environment variable. JAR hasil build lama dihapus dari versi sumber; selalu bangun ulang dari kode.

Dokumen [PRD awal](Lost%26FoundCampus/Lost%26FoundCampus/PRD.md) dipertahankan sebagai referensi. Implementasi Spring Boot dan penyederhanaannya dijelaskan pada panduan aplikasi.
