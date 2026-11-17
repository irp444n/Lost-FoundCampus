package com.lostfound.praktikum;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.assertj.core.api.Assertions.assertThat;

class DemoThreadTest {
    @Test void duaLaporanSerentakTersimpanDanMembentukSatuKlaim(@TempDir Path folder) throws Exception {
        var hasil = DemoThread.jalankan(folder);
        assertThat(hasil.get(2)).matches("Jurnal dibuka kembali\\. KLM1 \\| (LH1 \\+ LT2|LH2 \\+ LT1) \\| Menunggu Verifikasi");
        var catatan = Files.readAllLines(folder.resolve("riwayat.log"));
        assertThat(catatan).filteredOn(s -> s.startsWith("HILANG|")).hasSize(1);
        assertThat(catatan).filteredOn(s -> s.startsWith("TEMUAN|")).hasSize(1);
    }
}
