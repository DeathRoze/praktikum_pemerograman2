package inventaris.service;

/** Masukan atau operasi ditolak. Membawa bidang form yang bermasalah agar GUI dapat menandainya. */
public class ValidasiException extends Exception {
    private static final long serialVersionUID = 1L;

    public enum Bidang { KODE, NAMA, KATEGORI, JUMLAH, HARGA, PILIHAN }

    private final Bidang bidang;

    public ValidasiException(Bidang bidang, String pesan) {
        super(pesan);
        this.bidang = bidang;
    }

    public Bidang getBidang() {
        return bidang;
    }
}
