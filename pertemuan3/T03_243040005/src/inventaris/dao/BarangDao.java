package inventaris.dao;

import inventaris.model.Barang;
import java.util.List;
import java.util.Optional;

/**
 * Kontrak akses data barang. Pada Tugas 3 diimplementasikan di memori
 * (BarangDaoMemori); implementasi lain (mis. JDBC) dapat menggantikannya
 * tanpa mengubah GUI.
 */
public interface BarangDao {
    /** Salinan seluruh barang, sesuai urutan penambahan. */
    List<Barang> cariSemua();

    Optional<Barang> cariByKode(String kode);

    /** Menambah barang baru. Melempar IllegalStateException jika kode sudah ada. */
    void tambah(Barang barang);

    /** Mengganti barang berkode sama. Melempar IllegalStateException jika tidak ada. */
    void ubah(Barang barang);

    /** @return true jika ada barang yang dihapus. */
    boolean hapus(String kode);
}
