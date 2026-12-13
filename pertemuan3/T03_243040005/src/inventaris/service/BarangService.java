package inventaris.service;

import inventaris.dao.BarangDao;
import inventaris.model.Barang;
import inventaris.service.ValidasiException.Bidang;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

/**
 * Aturan aplikasi: kode harus unik, ubah/hapus hanya untuk barang yang ada.
 * GUI memanggil service, service memanggil DAO.
 */
public class BarangService {

    private final BarangDao dao;

    public BarangService(BarangDao dao) {
        this.dao = Objects.requireNonNull(dao, "dao");
    }

    public List<Barang> daftar() {
        return dao.cariSemua();
    }

    public int jumlahBarang() {
        return dao.cariSemua().size();
    }

    public void tambah(Barang barang) throws ValidasiException {
        Objects.requireNonNull(barang, "barang");
        if (dao.cariByKode(barang.getKode()).isPresent()) {
            throw new ValidasiException(Bidang.KODE,
                    "Kode \"" + barang.getKode() + "\" sudah dipakai oleh barang lain. "
                    + "Kode harus unik, gunakan kode yang berbeda.\n"
                    + "(Untuk mengubah barang yang sudah ada, pilih barangnya lalu tekan Ubah.)");
        }
        dao.tambah(barang);
    }

    public void ubah(Barang barang) throws ValidasiException {
        Objects.requireNonNull(barang, "barang");
        if (!dao.cariByKode(barang.getKode()).isPresent()) {
            throw new ValidasiException(Bidang.PILIHAN,
                    "Barang berkode \"" + barang.getKode() + "\" tidak ditemukan (mungkin sudah dihapus).");
        }
        dao.ubah(barang);
    }

    public void hapus(String kode) throws ValidasiException {
        if (!dao.hapus(kode)) {
            throw new ValidasiException(Bidang.PILIHAN,
                    "Barang berkode \"" + kode + "\" tidak ditemukan (mungkin sudah dihapus).");
        }
    }

    /** Daftar kategori yang dipakai, urut abjad, tanpa duplikat (tidak peka huruf besar/kecil). */
    public List<String> daftarKategori() {
        Set<String> hasil = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (Barang b : dao.cariSemua()) {
            hasil.add(b.getKategori());
        }
        return new ArrayList<>(hasil);
    }

    public BigDecimal totalNilaiPersediaan() {
        BigDecimal total = BigDecimal.ZERO;
        for (Barang b : dao.cariSemua()) {
            total = total.add(b.getNilaiPersediaan());
        }
        return total;
    }
}
