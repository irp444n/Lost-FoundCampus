package com.lostfound.service;
import com.lostfound.model.*;
import com.lostfound.util.*;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.*;

public final class SistemLostFound {
    private final FileHandler file;
    private final Map<String,Pengguna> pengguna=new LinkedHashMap<>();
    private final Map<String,Kategori> kategori=new LinkedHashMap<>();
    private final Map<String,Lokasi> lokasi=new LinkedHashMap<>();
    private final Map<String,Laporan> laporan=new LinkedHashMap<>();
    private final Map<String,Klaim> klaim=new LinkedHashMap<>();
    private final Map<String,Rating> rating=new LinkedHashMap<>();
    private final Set<String> aktif=new HashSet<>(), nomorInduk=new HashSet<>();
    private final List<Notifikasi> notifikasi=new ArrayList<>();
    private int urutanKategori=1, urutanLokasi=1;

    public SistemLostFound(Path folder) throws IOException {
        file=new FileHandler(folder);
        kategori.put("KT01",new Kategori("KT01","Lainnya"));
        lokasi.put("LK01",new Lokasi("LK01","Perpustakaan","G","Lobi"));
        for(String line:file.baca()) terapkan(line.split("\\|",-1));
    }
    private void catat(String... fields) throws IOException {
        for(String s:fields) if(s.contains("|") || s.contains("\n") || s.contains("\r"))
            throw new IllegalArgumentException("Isian tidak boleh mengandung | atau baris baru.");
        terapkan(fields);
        file.simpan(String.join("|",fields));
    }
    private static String wajib(String s) {
        if(s.isBlank()) throw new IllegalArgumentException("Isian wajib dilengkapi.");
        return s.strip();
    }
    private static <T> T pilih(Map<String,T> map,String id) {
        T value=map.get(id);
        if(value==null) throw new IllegalArgumentException("ID tidak ditemukan: "+id);
        return value;
    }
    public void daftar(boolean admin,String nama,String email,String nim,String password) throws IOException {
        email=email.strip().toLowerCase(Locale.ROOT);
        for(Pengguna p:pengguna.values()) if(p.email().equalsIgnoreCase(email)) throw new IllegalArgumentException("Email sudah terdaftar.");
        if(!admin && !email.matches("[^\\s@]+@student\\.uns\\.ac\\.id")) throw new IllegalArgumentException("Gunakan email @student.uns.ac.id.");
        if(admin && pengguna.values().stream().anyMatch(Admin.class::isInstance)) throw new IllegalArgumentException("Petugas pertama sudah ada.");
        if(nomorInduk.contains(nim.strip())) throw new IllegalArgumentException("Nomor induk sudah terdaftar.");
        catat(admin?"ADMIN":"PELAPOR",wajib(nama),wajib(email),wajib(nim),Kredensial.simpan(password));
    }
    public Pengguna masuk(String email,String password) {
        for(Pengguna u:pengguna.values()) {
            if(u.email().equalsIgnoreCase(email.strip()) && (u instanceof Admin || aktif.contains(u.id()))
                && u.login(email.strip(),password)) return u;
        }
        throw new IllegalArgumentException("Email atau kata sandi salah, atau akun belum diaktifkan.");
    }
    private void sesi(Pengguna u,boolean petugas) {
        if(u==null || pengguna.get(u.id())!=u || !u.sedangLogin() || (u instanceof Admin)!=petugas)
            throw new IllegalArgumentException("Akses tidak diizinkan.");
    }
    public List<String> pilihan() {
        List<String> result=new ArrayList<>();
        kategori.values().forEach(k->result.add(k.id()+" "+k.nama()));
        lokasi.values().forEach(l->result.add(l.id()+" "+l.gedung()+" "+l.lantai()+" "+l.area()));
        return result;
    }
    public void tambahKategori(Pengguna u,String nama) throws IOException {
        sesi(u,true); nama=wajib(nama);
        for(Kategori k:kategori.values()) if(k.nama().equalsIgnoreCase(nama)) throw new IllegalArgumentException("Kategori sudah ada.");
        catat("KATEGORI",nama);
    }
    public void tambahLokasi(Pengguna u,String gedung,String lantai,String area) throws IOException {
        sesi(u,true); catat("LOKASI",wajib(gedung),wajib(lantai),area.strip());
    }
    public void ubahKategori(Pengguna u,String id,String nama) throws IOException {
        sesi(u,true);
        pilih(kategori,id);
        for(Kategori k:kategori.values()) if(!k.id().equals(id) && k.nama().equalsIgnoreCase(nama.strip()))
            throw new IllegalArgumentException("Nama kategori sudah dipakai.");
        catat("UBAH_KATEGORI",id,wajib(nama));
    }
    public void ubahLokasi(Pengguna u,String id,String gedung,String lantai,String area) throws IOException {
        sesi(u,true); pilih(lokasi,id); catat("UBAH_LOKASI",id,wajib(gedung),wajib(lantai),area.strip());
    }
    public void hapusMaster(Pengguna u,String id) throws IOException {
        sesi(u,true);
        if(kategori.containsKey(id)) {
            if(laporan.values().stream().anyMatch(l->l.barang().kategori().id().equals(id)))
                throw new IllegalArgumentException("Kategori masih digunakan.");
            catat("HAPUS_KATEGORI",id);
        } else {
            pilih(lokasi,id);
            if(laporan.values().stream().anyMatch(l->l.lokasi().id().equals(id)))
                throw new IllegalArgumentException("Lokasi masih digunakan.");
            catat("HAPUS_LOKASI",id);
        }
    }
    public void bacaNotifikasi(Pengguna u) throws IOException {
        sesi(u,false);
        if(notifikasi.stream().anyMatch(n->n.penerima()==u && !n.dibaca())) catat("DIBACA",u.id());
    }
    public void aktifkan(Pengguna u,String id) throws IOException {
        sesi(u,true);
        if(!(pilih(pengguna,id) instanceof Pelapor)) throw new IllegalArgumentException("Pilih pelapor.");
        catat("AKTIF",id);
    }
    public void profil(Pengguna u,String nama,String wa) throws IOException {
        sesi(u,u instanceof Admin);
        catat("PROFIL",u.id(),wajib(nama),wajib(wa));
    }
    public void password(Pengguna u,String lama,String baru) throws IOException {
        sesi(u,u instanceof Admin);
        if (!u.cocokPassword(lama)) throw new IllegalArgumentException("Kata sandi lama salah.");
        catat("SANDI",u.id(),Kredensial.simpan(baru));
    }
    public void lapor(Pengguna u,boolean hilang,String nama,String deskripsi,String kat,String lok,LocalDate tanggal) throws IOException {
        sesi(u,false);
        pilih(kategori,kat); pilih(lokasi,lok);
        if(tanggal.isAfter(LocalDate.now(java.time.ZoneId.of("Asia/Jakarta")))) throw new IllegalArgumentException("Tanggal di masa depan.");
        catat(hilang?"HILANG":"TEMUAN",u.id(),wajib(nama),deskripsi.strip(),kat,lok,tanggal.toString());
    }
    public void bukti(Pengguna u,String id,String teks) throws IOException {
        sesi(u,false);
        if(pilih(klaim,id).hilang().pelapor()!=u) throw new IllegalArgumentException("Bukan klaim Anda.");
        catat("BUKTI",id,wajib(teks));
    }
    public void verifikasi(Pengguna u,String id,boolean setuju) throws IOException {
        sesi(u,true); pilih(klaim,id); catat(setuju?"SETUJU":"TOLAK",id);
    }
    public void serahkan(Pengguna u,String id) throws IOException {
        sesi(u,true); pilih(klaim,id); catat("SERAH",id);
    }
    public void nilai(Pengguna u,String id,int skor,String ulasan) throws IOException {
        sesi(u,false); pilih(klaim,id);
        if(rating.containsKey(id)) throw new IllegalArgumentException("Klaim sudah dinilai.");
        catat("RATING",id,u.id(),Integer.toString(skor),ulasan.strip());
    }
    public List<String> riwayat(Pengguna u) {
        boolean admin=u instanceof Admin;
        sesi(u,admin);
        List<String> hasil=new ArrayList<>();
        if(admin) for(Pengguna p:pengguna.values()) if(p instanceof Pelapor m)
            hasil.add(m.id()+" "+m.nama()+" NIM "+m.nim()+" "+(aktif.contains(m.id())?"aktif":"menunggu aktivasi"));
        for(Laporan l:laporan.values()) if(admin || l.pelapor()==u) hasil.add(l.ringkasan());
        for(Klaim k:klaim.values()) if(admin || k.hilang().pelapor()==u || k.temuan().pelapor()==u) {
            hasil.add(k.ringkasan());
            if(admin || k.hilang().pelapor()==u) hasil.add("Bukti: "+k.bukti());
            Rating r=rating.get(k.id()); if(r!=null) hasil.add("Rating: "+r.skor()+"/5 "+r.ulasan());
        }
        for(Notifikasi n:notifikasi) if(n.penerima()==u) hasil.add("Notifikasi "+(n.dibaca()?"[dibaca] ":"[baru] ")+n.klaim().id()+": "+n.pesan());
        return hasil;
    }
    private void terapkan(String[] a) {
        switch(a[0]) {
            case "ADMIN","PELAPOR" -> {
                String id="PGN"+(pengguna.size()+1);
                Pengguna p=a[0].equals("ADMIN")?new Admin(id,a[1],a[2],a[4],true):new Pelapor(id,a[1],a[2],a[4],a[3]);
                pengguna.put(id,p); nomorInduk.add(a[3]);
            }
            case "AKTIF" -> aktif.add(a[1]);
            case "PROFIL" -> pilih(pengguna,a[1]).updateProfil(a[2],a[3]);
            case "SANDI" -> pilih(pengguna,a[1]).gantiHash(a[2]);
            case "KATEGORI" -> {
                String id=String.format("KT%02d",++urutanKategori);
                kategori.put(id,new Kategori(id,a[1]));
            }
            case "LOKASI" -> {
                String id=String.format("LK%02d",++urutanLokasi);
                lokasi.put(id,new Lokasi(id,a[1],a[2],a[3]));
            }
            case "HILANG","TEMUAN" -> {
                boolean h=a[0].equals("HILANG"); String id=(h?"LH":"LT")+(laporan.size()+1);
                Pelapor p=(Pelapor)pilih(pengguna,a[1]);
                Barang b=new Barang(a[2],a[3],pilih(kategori,a[4]),h?"Hilang":"Ditemukan");
                Lokasi l=pilih(lokasi,a[5]); LocalDate d=LocalDate.parse(a[6]);
                laporan.put(id,h?new LaporanHilang(id,p,b,l,d):new LaporanTemuan(id,p,b,l,d));
                cocokkan();
            }
            case "BUKTI" -> pilih(klaim,a[1]).bukti(a[2]);
            case "UBAH_KATEGORI" -> pilih(kategori,a[1]).ubah(a[2]);
            case "UBAH_LOKASI" -> pilih(lokasi,a[1]).ubah(a[2],a[3],a[4]);
            case "HAPUS_KATEGORI" -> kategori.remove(a[1]);
            case "HAPUS_LOKASI" -> lokasi.remove(a[1]);
            case "DIBACA" -> notifikasi.stream().filter(n->n.penerima().id().equals(a[1])).forEach(Notifikasi::tandaiDibaca);
            case "SETUJU","TOLAK","SERAH" -> {
                Klaim k=pilih(klaim,a[1]);
                if(a[0].equals("SERAH")) k.serahkan(); else k.putuskan(a[0].equals("SETUJU"));
                beriKabar(k,k.status());
                if(a[0].equals("TOLAK")) cocokkan();
            }
            case "RATING" -> rating.put(a[1],new Rating(pilih(klaim,a[1]),(Pelapor)pilih(pengguna,a[2]),Integer.parseInt(a[3]),a[4]));
            default -> throw new IllegalArgumentException("Jenis catatan tidak dikenal.");
        }
    }
    private void cocokkan() {
        for(Laporan a:laporan.values()) {
            if(!(a instanceof LaporanHilang h) || !h.terbuka()) continue;
            LaporanTemuan terbaik=null; int batas=3;
            for(Laporan b:laporan.values()) {
                if(!(b instanceof LaporanTemuan t) || !t.terbuka() || h.pelapor()==t.pelapor()) continue;
                if(klaim.values().stream().anyMatch(k->k.hilang()==h && k.temuan()==t)) continue;
                int skor=h.hitungSkor(t);
                if(skor>=batas) { terbaik=t; batas=skor+1; }
            }
            if(terbaik!=null) {
                Klaim k=new Klaim("KLM"+(klaim.size()+1),h,terbaik);
                klaim.put(k.id(),k); beriKabar(k,"Ada kecocokan. Pemilik perlu mengisi bukti.");
            }
        }
    }
    private void beriKabar(Klaim k,String pesan) {
        notifikasi.add(new Notifikasi(k.hilang().pelapor(),k,pesan));
        notifikasi.add(new Notifikasi(k.temuan().pelapor(),k,pesan));
    }
}
