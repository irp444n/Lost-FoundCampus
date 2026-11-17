package com.lostfound;

import com.lostfound.model.*;
import com.lostfound.service.SistemLostFound;
import com.lostfound.util.AturanCocok;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.time.LocalDate;
import static org.assertj.core.api.Assertions.*;

class AlurPraktikumTest {
    @Test void aturanOperasionalMenggunakanBatasTigaDanTujuhHari() {
        LocalDate d=LocalDate.of(2026,10,1);
        assertThat(AturanCocok.bandingkan("tas biru","Tas ransel",true,false,d,d.plusDays(7)).skor()).isEqualTo(5);
        assertThat(AturanCocok.bandingkan("tas biru","kunci",true,false,d,d.plusDays(8)).skor()).isEqualTo(2);
    }

    @Test void keputusanBuktiRatingDanRiwayatTersimpan(@TempDir Path folder) throws Exception {
        var s=new SistemLostFound(folder);
        String password="Kampus1234";
        s.daftar(true,"Petugas","admin@uns.ac.id","900",password);
        s.daftar(false,"Pemilik","a@student.uns.ac.id","001",password);
        s.daftar(false,"Penemu","b@student.uns.ac.id","002",password);
        var admin=s.masuk("admin@uns.ac.id",password);
        s.aktifkan(admin,"PGN2"); s.aktifkan(admin,"PGN3");
        var a=s.masuk("a@student.uns.ac.id",password);
        var b=s.masuk("b@student.uns.ac.id",password);
        LocalDate d=LocalDate.of(2026,1,1);
        s.lapor(a,true,"Jam biru","Tali kain","KT01","LK01",d);
        s.lapor(b,false,"Jam biru","Tali kain","KT01","LK01",d);
        assertThatThrownBy(()->s.verifikasi(admin,"KLM1",true)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(()->s.bukti(b,"KLM1","Milik saya")).isInstanceOf(IllegalArgumentException.class);
        s.bukti(a,"KLM1","Ada ukiran tersembunyi");
        assertThat(s.riwayat(b)).noneMatch(line->line.contains("ukiran"));
        s.verifikasi(admin,"KLM1",true);
        assertThatThrownBy(()->s.nilai(a,"KLM1",5,"Cepat")).isInstanceOf(IllegalArgumentException.class);
        s.serahkan(admin,"KLM1"); s.nilai(a,"KLM1",5,"Cepat");
        s.bacaNotifikasi(a);
        assertThatThrownBy(()->s.hapusMaster(admin,"KT01")).isInstanceOf(IllegalArgumentException.class);
        var restored=new SistemLostFound(folder);
        var owner=restored.masuk("a@student.uns.ac.id",password);
        assertThat(restored.riwayat(owner)).contains("Rating: 5/5 Cepat","KLM1 | LH1 + LT2 | Selesai");
        assertThatThrownBy(()->restored.nilai(owner,"KLM1",4,"Ulang")).isInstanceOf(IllegalArgumentException.class);
    }
}
