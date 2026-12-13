package inventaris.ui;

import java.awt.Component;

/**
 * Pesan kepada pengguna. Dipisahkan dari panel agar panel dapat diuji tanpa
 * menampilkan dialog sungguhan (lihat DialogSwing untuk implementasi asli).
 */
public interface Pemberitahuan {

    String TOMBOL_HAPUS = "Ya, hapus";
    String TOMBOL_BATAL = "Batal";

    /** Masukan atau operasi ditolak. */
    void galat(Component induk, String judul, String pesan);

    /** Peringatan, mis. belum ada baris terpilih. */
    void peringatan(Component induk, String judul, String pesan);

    /** @return true jika pengguna memilih menghapus; false untuk Batal atau dialog ditutup. */
    boolean konfirmasiHapus(Component induk, String pesan);
}
