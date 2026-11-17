-- Jalankan sekali di HeidiSQL sebagai administrator MySQL Laragon 8.4.
-- MySQL menampilkan generated password hanya ketika membuat akun baru.
CREATE DATABASE IF NOT EXISTS campusfound CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'campusfound_app'@'127.0.0.1' IDENTIFIED BY RANDOM PASSWORD;
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, DROP, INDEX, REFERENCES
  ON campusfound.* TO 'campusfound_app'@'127.0.0.1';
SHOW GRANTS FOR 'campusfound_app'@'127.0.0.1';
