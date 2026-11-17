-- Jalankan sekali untuk menyiapkan basis data praktikum yang kosong.
-- Jika sudah ada, gunakan lab tersebut dan lanjutkan sesuai README.
CREATE DATABASE campus_rps_lab CHARACTER SET utf8mb4;
USE campus_rps_lab;
SELECT DATABASE() AS database_terpilih;
-- Selanjutnya jalankan migrasi web dalam urutan versi di database ini.
