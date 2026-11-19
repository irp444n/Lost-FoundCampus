-- Jalankan pada instance praktikum memakai administrator DBMS.
-- Perintah CREATE USER mengharuskan nama baru. Hentikan bila sudah ada.
-- Akun terkunci ini memperagakan hak akses tanpa menyediakan akses login.
USE campus_sql_demo;
CREATE USER 'sql_demo_pembaca'@'localhost' ACCOUNT LOCK;
GRANT SELECT ON campus_sql_demo.v_laporan_terbuka TO 'sql_demo_pembaca'@'localhost';
SHOW GRANTS FOR 'sql_demo_pembaca'@'localhost';
REVOKE SELECT ON campus_sql_demo.v_laporan_terbuka FROM 'sql_demo_pembaca'@'localhost';
SHOW GRANTS FOR 'sql_demo_pembaca'@'localhost';
DROP USER 'sql_demo_pembaca'@'localhost';
