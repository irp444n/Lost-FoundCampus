-- Jalankan pada instance praktikum memakai administrator DBMS.
-- Perintah CREATE USER mengharuskan nama baru. Hentikan bila sudah ada.
-- Akun terkunci ini memperagakan hak akses tanpa menyediakan akses login.
USE campus_rps_lab;
CREATE USER 'rps_pembaca_campusfound'@'localhost' ACCOUNT LOCK;
GRANT SELECT ON campus_rps_lab.v_laporan_terbuka TO 'rps_pembaca_campusfound'@'localhost';
SHOW GRANTS FOR 'rps_pembaca_campusfound'@'localhost';
REVOKE SELECT ON campus_rps_lab.v_laporan_terbuka FROM 'rps_pembaca_campusfound'@'localhost';
SHOW GRANTS FOR 'rps_pembaca_campusfound'@'localhost';
DROP USER 'rps_pembaca_campusfound'@'localhost';
