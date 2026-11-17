package com.lostfound.util;
import java.nio.file.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Satu transaksi menu menjadi satu baris. Penggantian atomik menjaga jurnal lama jika penulisan gagal. */
public final class FileHandler {
    private final Path file;
    private final List<String> baris;
    public FileHandler(Path folder) throws IOException {
        Files.createDirectories(folder);
        file=folder.resolve("riwayat.log");
        baris=Files.exists(file)? Files.readAllLines(file,StandardCharsets.UTF_8) : new ArrayList<>();
    }
    public List<String> baca() { return List.copyOf(baris); }
    public void simpan(String record) throws IOException {
        List<String> baru=new ArrayList<>(baris);
        baru.add(record);
        Path sementara=Files.createTempFile(file.getParent(),"simpan-", ".tmp");
        try {
            Files.write(sementara,baru,StandardCharsets.UTF_8);
            Files.move(sementara,file,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
            baris.add(record);
        } finally { Files.deleteIfExists(sementara); }
    }
}
