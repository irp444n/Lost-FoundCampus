-- Versi lama mencatat penonaktifan tanpa ID target. Jika ada tindakan
-- tersebut, akun lama yang ambigu tetap memerlukan pemeriksaan petugas.
UPDATE pengguna SET status_akun = 'aktif'
WHERE role = 'pelapor' AND status_akun = 'nonaktif'
  AND EXISTS (SELECT 1 FROM pelapor WHERE pelapor.id_pengguna = pengguna.id_pengguna)
  AND NOT EXISTS (SELECT 1 FROM activity WHERE action = 'Menonaktifkan akun');
