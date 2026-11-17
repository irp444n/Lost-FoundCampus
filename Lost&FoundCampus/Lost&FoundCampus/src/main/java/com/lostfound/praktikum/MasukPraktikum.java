package com.lostfound.praktikum;

import com.lostfound.model.Pengguna;
import com.lostfound.service.SistemLostFound;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import javax.swing.*;

public final class MasukPraktikum {
    public static void main(String[] args) throws Exception {
        Path folder = Path.of(System.getProperty("campus.data", "data/praktikum"));
        Files.createDirectories(folder);
        try (FileChannel channel = FileChannel.open(folder.resolve("sesi.lock"),
                StandardOpenOption.WRITE, StandardOpenOption.CREATE);
             var kunci = channel.tryLock()) {
            if (kunci == null) {
                System.out.println("Tutup sesi konsol atau Swing praktikum yang sedang menggunakan data ini.");
                return;
            }
            SistemLostFound sistem = new SistemLostFound(folder);
            CountDownLatch ditutup = new CountDownLatch(1);
            SwingUtilities.invokeAndWait(() -> buka(sistem, ditutup));
            ditutup.await();
        }
    }

    private static void buka(SistemLostFound sistem, CountDownLatch ditutup) {
        JFrame frame = new JFrame("CampusFound | Riwayat praktikum");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            @Override public void windowClosed(WindowEvent event) { ditutup.countDown(); }
        });
        JTextField email = new JTextField(24);
        JPasswordField sandi = new JPasswordField(24);
        JButton masuk = new JButton("Masuk");
        JLabel pesan = new JLabel("Gunakan akun yang didaftarkan di konsol praktikum.");
        JPanel isian = new JPanel(new GridLayout(0, 1, 0, 4));
        isian.add(new JLabel("Email praktikum"));
        isian.add(email);
        isian.add(new JLabel("Kata sandi"));
        isian.add(sandi);
        isian.add(masuk);
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        panel.add(isian, BorderLayout.CENTER);
        panel.add(pesan, BorderLayout.SOUTH);
        frame.setContentPane(panel);
        frame.getRootPane().setDefaultButton(masuk);
        masuk.addActionListener(event -> {
            masuk.setEnabled(false);
            String alamat = email.getText();
            char[] kataSandi = sandi.getPassword();
            sandi.setText("");
            pesan.setText("Memeriksa akun...");
            new SwingWorker<Pengguna, Void>() {
                @Override protected Pengguna doInBackground() {
                    try { return sistem.masuk(alamat, new String(kataSandi)); }
                    finally { Arrays.fill(kataSandi, '\0'); }
                }
                @Override protected void done() {
                    if (!frame.isDisplayable()) return;
                    try {
                        Pengguna pengguna = get();
                        FormRiwayat riwayat = new FormRiwayat(sistem, pengguna);
                        frame.setContentPane(riwayat);
                        frame.getRootPane().setDefaultButton(riwayat.cari);
                        frame.setTitle("Riwayat praktikum | " + pengguna.nama());
                        frame.addWindowListener(new WindowAdapter() {
                            @Override public void windowClosing(WindowEvent e) { pengguna.logout(); }
                        });
                        frame.pack();
                        riwayat.input.requestFocusInWindow();
                    } catch (ExecutionException ex) {
                        pesan.setText("Email atau kata sandi salah.");
                        masuk.setEnabled(true);
                        sandi.requestFocusInWindow();
                    } catch (InterruptedException ex) {
                        Thread.currentThread().interrupt();
                        frame.dispose();
                    }
                }
            }.execute();
        });
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
