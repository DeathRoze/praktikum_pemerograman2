package inventaris.service;

import inventaris.model.Barang;
import inventaris.service.ValidasiException.Bidang;
import java.math.BigDecimal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Mengubah teks dari form menjadi nilai bertipe, sekaligus memeriksa aturan
 * masukan. Tidak bergantung pada Swing sehingga dapat diuji tanpa GUI.
 *
 * Aturan angka sengaja ketat (hanya angka 0-9) agar nilai seperti "NaN",
 * "1e3", atau "15.000" tidak diterima atau salah dibaca diam-diam.
 */
public final class Masukan {

    private static final Pattern BILANGAN_BULAT = Pattern.compile("\\d+");
    private static final Pattern ANGKA_NEGATIF = Pattern.compile("-\\s*\\d+([.,]\\d+)?");
    private static final Pattern HARGA = Pattern.compile("(\\d+)([.,](\\d{1,2}))?");

    private Masukan() { }

    public static Barang bacaBarang(String kode, String nama, String kategori,
                                    String jumlah, String harga) throws ValidasiException {
        String k = bacaKode(kode);
        String n = bacaNama(nama);
        String kat = bacaKategori(kategori);
        int j = bacaJumlah(jumlah);
        BigDecimal h = bacaHarga(harga);
        return new Barang(k, n, kat, j, h);
    }

    public static String bacaKode(String teks) throws ValidasiException {
        String t = potong(teks);
        if (t.isEmpty()) {
            throw new ValidasiException(Bidang.KODE, "Kode wajib diisi.");
        }
        if (t.length() > Barang.MAKS_KODE) {
            throw new ValidasiException(Bidang.KODE, "Kode maksimal " + Barang.MAKS_KODE + " karakter.");
        }
        if (!Barang.POLA_KODE.matcher(t).matches()) {
            throw new ValidasiException(Bidang.KODE,
                    "Kode hanya boleh berisi huruf, angka, titik, minus (-), dan garis bawah (_), tanpa spasi.");
        }
        return t;
    }

    public static String bacaNama(String teks) throws ValidasiException {
        String t = potong(teks);
        if (t.isEmpty()) {
            throw new ValidasiException(Bidang.NAMA, "Nama barang wajib diisi.");
        }
        if (t.length() > Barang.MAKS_NAMA) {
            throw new ValidasiException(Bidang.NAMA, "Nama maksimal " + Barang.MAKS_NAMA + " karakter.");
        }
        return t;
    }

    public static String bacaKategori(String teks) throws ValidasiException {
        String t = potong(teks);
        if (t.isEmpty()) {
            throw new ValidasiException(Bidang.KATEGORI, "Kategori wajib diisi.");
        }
        if (t.length() > Barang.MAKS_KATEGORI) {
            throw new ValidasiException(Bidang.KATEGORI, "Kategori maksimal " + Barang.MAKS_KATEGORI + " karakter.");
        }
        return t;
    }

    public static int bacaJumlah(String teks) throws ValidasiException {
        String t = potong(teks);
        if (t.isEmpty()) {
            throw new ValidasiException(Bidang.JUMLAH, "Jumlah wajib diisi (isi 0 jika stok kosong).");
        }
        if (ANGKA_NEGATIF.matcher(t).matches()) {
            throw new ValidasiException(Bidang.JUMLAH, "Jumlah tidak boleh negatif.");
        }
        if (!BILANGAN_BULAT.matcher(t).matches()) {
            throw new ValidasiException(Bidang.JUMLAH,
                    "Jumlah harus berupa bilangan bulat (hanya angka 0-9), bukan huruf atau desimal. Contoh: 25.");
        }
        try {
            return Integer.parseInt(t);
        } catch (NumberFormatException e) {
            throw new ValidasiException(Bidang.JUMLAH, "Jumlah terlalu besar (maksimal 2147483647).");
        }
    }

    public static BigDecimal bacaHarga(String teks) throws ValidasiException {
        String t = potong(teks);
        if (t.isEmpty()) {
            throw new ValidasiException(Bidang.HARGA, "Harga wajib diisi (isi 0 jika gratis).");
        }
        if (ANGKA_NEGATIF.matcher(t).matches()) {
            throw new ValidasiException(Bidang.HARGA, "Harga tidak boleh negatif.");
        }
        Matcher m = HARGA.matcher(t);
        if (!m.matches()) {
            throw new ValidasiException(Bidang.HARGA,
                    "Harga harus berupa angka tanpa huruf dan tanpa pemisah ribuan, "
                    + "maksimal 2 angka desimal. Contoh: 15000 atau 15000.50.");
        }
        String teksAngka = m.group(1) + (m.group(3) == null ? "" : "." + m.group(3));
        BigDecimal h = new BigDecimal(teksAngka);
        if (h.compareTo(Barang.MAKS_HARGA) > 0) {
            throw new ValidasiException(Bidang.HARGA, "Harga terlalu besar (maksimal 999999999999.99).");
        }
        return h;
    }

    private static String potong(String teks) {
        return teks == null ? "" : teks.trim();
    }
}
