package inventaris.ui;

import java.awt.Component;
import javax.swing.JOptionPane;

/** Implementasi Pemberitahuan memakai dialog Swing (JOptionPane). */
public class DialogSwing implements Pemberitahuan {

    /** Lebar maksimum satu baris pesan (karakter) agar dialog tidak terlalu lebar. */
    public static final int LEBAR_BARIS = 62;

    /** Memecah teks panjang menjadi beberapa baris pada batas kata; baris baru yang sudah ada dipertahankan. */
    public static String bungkus(String teks, int maks) {
        StringBuilder hasil = new StringBuilder();
        for (String baris : teks.split("\n", -1)) {
            StringBuilder sekarang = new StringBuilder();
            for (String kata : baris.split(" ")) {
                if (sekarang.length() > 0 && sekarang.length() + 1 + kata.length() > maks) {
                    hasil.append(sekarang).append('\n');
                    sekarang.setLength(0);
                }
                if (sekarang.length() > 0) {
                    sekarang.append(' ');
                }
                sekarang.append(kata);
            }
            hasil.append(sekarang).append('\n');
        }
        hasil.setLength(hasil.length() - 1);
        return hasil.toString();
    }

    @Override
    public void galat(Component induk, String judul, String pesan) {
        JOptionPane.showMessageDialog(induk, bungkus(pesan, LEBAR_BARIS), judul, JOptionPane.ERROR_MESSAGE);
    }

    @Override
    public void peringatan(Component induk, String judul, String pesan) {
        JOptionPane.showMessageDialog(induk, bungkus(pesan, LEBAR_BARIS), judul, JOptionPane.WARNING_MESSAGE);
    }

    @Override
    public boolean konfirmasiHapus(Component induk, String pesan) {
        Object[] pilihan = {TOMBOL_HAPUS, TOMBOL_BATAL};
        // Pilihan awal "Batal": menekan Enter tidak langsung menghapus.
        int jawaban = JOptionPane.showOptionDialog(induk, pesan, "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE, null, pilihan, TOMBOL_BATAL);
        return jawaban == 0;
    }
}
