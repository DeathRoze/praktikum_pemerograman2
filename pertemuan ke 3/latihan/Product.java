package Pertemuan3.Latihan;

public class Product {
    private final long kode;
    private final String judul;
    private final int jumlah;

    public Product(long kode, String judul, int jumlah) {
        this.kode = kode;
        this.judul = judul;
        this.jumlah = jumlah;
    }

    public long getKode() {
        return kode;
    }
    
    // Tambahan getter agar bisa dibaca oleh TableModel
    public String getJudul() {
        return judul;
    }

    public int getJumlah() {
        return jumlah;
    }
}