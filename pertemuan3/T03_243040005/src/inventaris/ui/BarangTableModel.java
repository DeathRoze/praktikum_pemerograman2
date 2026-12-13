package inventaris.ui;

import inventaris.model.Barang;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;

/**
 * Model tabel bertipe jelas untuk daftar barang. Model hanya menyimpan
 * snapshot untuk ditampilkan; sumber data tetap BarangService/DAO.
 * Semua sel hanya-baca: perubahan data lewat form dan tombol.
 */
public class BarangTableModel extends AbstractTableModel {
    private static final long serialVersionUID = 1L;

    public static final int KOL_KODE = 0;
    public static final int KOL_NAMA = 1;
    public static final int KOL_KATEGORI = 2;
    public static final int KOL_JUMLAH = 3;
    public static final int KOL_HARGA = 4;
    public static final int KOL_NILAI = 5;

    private static final String[] NAMA_KOLOM = {
        "Kode", "Nama Barang", "Kategori", "Jumlah", "Harga", "Nilai Persediaan"
    };
    // Tipe ditentukan dari definisi kolom (bukan dari baris pertama), sehingga
    // sorting benar walaupun tabel kosong.
    private static final Class<?>[] TIPE_KOLOM = {
        String.class, String.class, String.class, Integer.class, BigDecimal.class, BigDecimal.class
    };

    private List<Barang> data = new ArrayList<>();

    /** Mengganti isi model dengan salinan daftar, lalu memberi tahu JTable. */
    public void setData(List<Barang> sumber) {
        if (sumber == null) {
            throw new IllegalArgumentException("Daftar tidak boleh null.");
        }
        List<Barang> salinan = new ArrayList<>(sumber);
        for (Barang b : salinan) {
            if (b == null) {
                throw new IllegalArgumentException("Elemen tidak boleh null.");
            }
        }
        data = salinan;
        fireTableDataChanged();
    }

    /** @param barisModel indeks MODEL (bukan indeks tampilan JTable). */
    public Barang getBarang(int barisModel) {
        return data.get(barisModel);
    }

    /** @return indeks model barang berkode tersebut, atau -1 jika tidak ada. */
    public int cariBarisModel(String kode) {
        String kunci = Barang.kunciDari(kode);
        for (int i = 0; i < data.size(); i++) {
            if (data.get(i).getKunci().equals(kunci)) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public int getRowCount() {
        return data.size();
    }

    @Override
    public int getColumnCount() {
        return NAMA_KOLOM.length;
    }

    @Override
    public String getColumnName(int kolomModel) {
        return NAMA_KOLOM[kolomModel];
    }

    @Override
    public Class<?> getColumnClass(int kolomModel) {
        if (kolomModel < 0 || kolomModel >= TIPE_KOLOM.length) {
            throw new IndexOutOfBoundsException("Kolom tidak dikenal: " + kolomModel);
        }
        return TIPE_KOLOM[kolomModel];
    }

    @Override
    public Object getValueAt(int barisModel, int kolomModel) {
        Barang b = data.get(barisModel);
        switch (kolomModel) {
            case KOL_KODE: return b.getKode();
            case KOL_NAMA: return b.getNama();
            case KOL_KATEGORI: return b.getKategori();
            case KOL_JUMLAH: return b.getJumlah();
            case KOL_HARGA: return b.getHarga();
            case KOL_NILAI: return b.getNilaiPersediaan();
            default: throw new IndexOutOfBoundsException("Kolom tidak dikenal: " + kolomModel);
        }
    }

    @Override
    public boolean isCellEditable(int barisModel, int kolomModel) {
        return false;
    }
}
