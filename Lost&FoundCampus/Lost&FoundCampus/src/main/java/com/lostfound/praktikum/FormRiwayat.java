package com.lostfound.praktikum;

import com.lostfound.model.Pengguna;
import com.lostfound.service.SistemLostFound;
import java.awt.*;
import java.util.Locale;
import javax.swing.*;

public class FormRiwayat extends JPanel {
    final JTextField input = new JTextField(12);
    final JTextArea hasil = new JTextArea(5, 38);
    final JButton cari = new JButton("Cari Status");
    final JButton reset = new JButton("Reset");

    FormRiwayat(SistemLostFound sistem, Pengguna pengguna) {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JPanel form = new JPanel(new GridLayout(1, 2, 8, 0));
        form.add(new JLabel("ID laporan"));
        form.add(input);
        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        aksi.add(cari);
        aksi.add(reset);
        hasil.setEditable(false);
        hasil.setText("Masukkan ID laporan.");
        add(form, BorderLayout.NORTH);
        add(new JScrollPane(hasil), BorderLayout.CENTER);
        add(aksi, BorderLayout.SOUTH);
        cari.addActionListener(e -> tampilkan(sistem, pengguna));
        reset.addActionListener(e -> {
            input.setText("");
            hasil.setText("Masukkan ID laporan.");
            input.requestFocusInWindow();
        });
    }

    void tampilkan(SistemLostFound sistem, Pengguna pengguna) {
        String id = input.getText().strip().toUpperCase(Locale.ROOT);
        if (id.isEmpty()) {
            hasil.setText("ID laporan wajib diisi.");
            return;
        }
        if (!id.matches("(LH|LT)[1-9][0-9]*")) {
            hasil.setText("Gunakan ID seperti LH1 atau LT2.");
            return;
        }
        try {
            for (String baris : sistem.riwayat(pengguna)) {
                if (baris.startsWith("Kehilangan " + id + " | ") ||
                    baris.startsWith("Penemuan " + id + " | ")) {
                    String[] data = baris.split(" \\| ", 5);
                    hasil.setText(data[0] + "\nBarang: " + data[1]
                        + "\nLokasi: " + data[2] + "\nStatus laporan: "
                        + data[3] + "\nStatus barang: " + data[4]);
                    return;
                }
            }
            hasil.setText("Laporan tidak ditemukan dalam riwayat.");
        } catch (IllegalArgumentException ex) {
            hasil.setText("Silakan masuk kembali.");
        }
    }

    static void buka(SistemLostFound sistem, Pengguna pengguna) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Riwayat Lost and Found Campus");
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.setContentPane(new FormRiwayat(sistem, pengguna));
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
