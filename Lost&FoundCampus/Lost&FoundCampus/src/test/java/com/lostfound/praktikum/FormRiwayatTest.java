package com.lostfound.praktikum;

import com.lostfound.service.SistemLostFound;
import java.nio.file.Path;
import java.time.LocalDate;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.assertj.core.api.Assertions.assertThat;

class FormRiwayatTest {
    @Test void tombolCariMematuhiSesiDanResetMenghapusHasil(@TempDir Path folder) throws Exception {
        var sistem = new SistemLostFound(folder);
        String sandi = "KampusTest123";
        sistem.daftar(false, "Pemilik", "pemilik@student.uns.ac.id", "001", sandi);
        sistem.daftar(false, "Penemu", "penemu@student.uns.ac.id", "002", sandi);
        var pemilik = sistem.masuk("pemilik@student.uns.ac.id", sandi);
        var penemu = sistem.masuk("penemu@student.uns.ac.id", sandi);
        LocalDate tanggal = LocalDate.of(2025, 1, 1);
        sistem.lapor(pemilik, true, "Jam biru", "Ukiran A", "KT01", "LK01", tanggal);
        sistem.lapor(penemu, false, "Jam biru", "Ukiran A", "KT01", "LK01", tanggal);
        SwingUtilities.invokeAndWait(() -> {
            var panel = new FormRiwayat(sistem, pemilik);
            panel.input.setText(" lh1 ");
            panel.cari.doClick();
            assertThat(panel.hasil.getText()).contains("Barang: Jam biru", "Status laporan: Menunggu Verifikasi");
            panel.input.setText("LT2");
            panel.cari.doClick();
            assertThat(panel.hasil.getText()).isEqualTo("Laporan tidak ditemukan dalam riwayat.");
            panel.reset.doClick();
            assertThat(panel.input.getText()).isEmpty();
            assertThat(panel.hasil.getText()).isEqualTo("Masukkan ID laporan.");
            panel.cari.doClick();
            assertThat(panel.hasil.getText()).isEqualTo("ID laporan wajib diisi.");
            pemilik.logout();
            panel.input.setText("LH1");
            panel.cari.doClick();
            assertThat(panel.hasil.getText()).isEqualTo("Silakan masuk kembali.");
        });
    }
}
