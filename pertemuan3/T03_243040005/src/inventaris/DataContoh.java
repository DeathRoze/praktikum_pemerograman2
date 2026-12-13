package inventaris;

import inventaris.model.Barang;
import inventaris.service.BarangService;
import inventaris.service.ValidasiException;
import java.math.BigDecimal;

/** Data awal (13 barang, 3 kategori) agar tabel tidak kosong saat aplikasi dibuka. */
public final class DataContoh {

    private DataContoh() { }

    public static void muat(BarangService service) {
        t(service, "ELK-001", "Mouse Nirkabel Logitech M171", "Elektronik", 25, "185000");
        t(service, "ELK-002", "Keyboard Mekanik 87 Tombol", "Elektronik", 12, "650000");
        t(service, "ELK-003", "Flashdisk 64 GB", "Elektronik", 40, "75000");
        t(service, "ELK-004", "Monitor LED 24 inci", "Elektronik", 6, "1650000");
        t(service, "ATK-001", "Buku Tulis 38 Lembar", "Alat Tulis", 120, "4500");
        t(service, "ATK-002", "Pulpen Gel Hitam", "Alat Tulis", 200, "3500");
        t(service, "ATK-003", "Spidol Papan Tulis", "Alat Tulis", 36, "9500");
        t(service, "ATK-004", "Kertas HVS A4 (1 rim)", "Alat Tulis", 30, "52000");
        t(service, "ATK-005", "Brosur Promosi (gratis)", "Alat Tulis", 50, "0");
        t(service, "PRB-001", "Kursi Kerja Ergonomis", "Perabot", 8, "875000");
        t(service, "PRB-002", "Meja Lipat", "Perabot", 15, "320000");
        t(service, "PRB-003", "Rak Buku 4 Tingkat", "Perabot", 5, "450000");
        t(service, "PRB-004", "Lampu Meja LED", "Perabot", 0, "99500.50");
    }

    private static void t(BarangService s, String kode, String nama, String kategori, int jumlah, String harga) {
        try {
            s.tambah(new Barang(kode, nama, kategori, jumlah, new BigDecimal(harga)));
        } catch (ValidasiException e) {
            throw new IllegalStateException("Data contoh tidak valid: " + e.getMessage(), e);
        }
    }
}
