package inventaris.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Data satu barang pada inventaris.
 *
 * Objek bersifat immutable: perubahan data dilakukan dengan membuat objek
 * Barang baru (lihat BarangService.ubah), sehingga snapshot yang dipegang
 * TableModel tidak dapat berubah lewat setter dari luar.
 *
 * Identitas barang adalah kode (tanpa membedakan huruf besar/kecil), bukan
 * posisi baris di tabel.
 */
public final class Barang {

    public static final int MAKS_KODE = 20;
    public static final int MAKS_NAMA = 100;
    public static final int MAKS_KATEGORI = 50;
    public static final BigDecimal MAKS_HARGA = new BigDecimal("999999999999.99");
    public static final Pattern POLA_KODE = Pattern.compile("[A-Za-z0-9._-]+");

    private final String kode;
    private final String nama;
    private final String kategori;
    private final int jumlah;
    private final BigDecimal harga;

    public Barang(String kode, String nama, String kategori, int jumlah, BigDecimal harga) {
        if (kode == null || kode.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode wajib diisi.");
        }
        if (kode.trim().length() > MAKS_KODE || !POLA_KODE.matcher(kode.trim()).matches()) {
            throw new IllegalArgumentException("Kode tidak valid.");
        }
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama wajib diisi.");
        }
        if (nama.trim().length() > MAKS_NAMA) {
            throw new IllegalArgumentException("Nama maksimal " + MAKS_NAMA + " karakter.");
        }
        if (kategori == null || kategori.trim().isEmpty()) {
            throw new IllegalArgumentException("Kategori wajib diisi.");
        }
        if (kategori.trim().length() > MAKS_KATEGORI) {
            throw new IllegalArgumentException("Kategori maksimal " + MAKS_KATEGORI + " karakter.");
        }
        if (jumlah < 0) {
            throw new IllegalArgumentException("Jumlah tidak boleh negatif.");
        }
        if (harga == null) {
            throw new IllegalArgumentException("Harga wajib diisi.");
        }
        if (harga.signum() < 0) {
            throw new IllegalArgumentException("Harga tidak boleh negatif.");
        }
        if (harga.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("Harga maksimal 2 angka desimal.");
        }
        if (harga.compareTo(MAKS_HARGA) > 0) {
            throw new IllegalArgumentException("Harga terlalu besar.");
        }
        this.kode = kode.trim();
        this.nama = nama.trim();
        this.kategori = kategori.trim();
        this.jumlah = jumlah;
        // Sudah dipastikan tidak lebih dari 2 desimal, jadi tidak ada pembulatan.
        this.harga = harga.setScale(2, RoundingMode.UNNECESSARY);
    }

    /** Kunci pembanding kode: tanpa spasi tepi dan tidak peka huruf besar/kecil. */
    public static String kunciDari(String kode) {
        return kode == null ? "" : kode.trim().toUpperCase(Locale.ROOT);
    }

    public String getKode() { return kode; }
    public String getNama() { return nama; }
    public String getKategori() { return kategori; }
    public int getJumlah() { return jumlah; }
    public BigDecimal getHarga() { return harga; }
    public String getKunci() { return kunciDari(kode); }

    /** Nilai persediaan = jumlah x harga. Dihitung setiap dipanggil, tidak disimpan. */
    public BigDecimal getNilaiPersediaan() {
        return harga.multiply(BigDecimal.valueOf(jumlah));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Barang)) return false;
        return getKunci().equals(((Barang) o).getKunci());
    }

    @Override
    public int hashCode() {
        return getKunci().hashCode();
    }

    @Override
    public String toString() {
        return kode + " - " + nama + " [" + kategori + "] x" + jumlah + " @ " + harga.toPlainString();
    }
}
