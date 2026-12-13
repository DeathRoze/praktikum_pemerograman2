package inventaris.dao;

import inventaris.model.Barang;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** Penyimpanan barang dalam koleksi di memori. Data hilang saat aplikasi ditutup. */
public class BarangDaoMemori implements BarangDao {

    // LinkedHashMap: menjaga urutan penambahan, pencarian per kode cepat.
    private final Map<String, Barang> data = new LinkedHashMap<>();

    @Override
    public List<Barang> cariSemua() {
        return new ArrayList<>(data.values());
    }

    @Override
    public Optional<Barang> cariByKode(String kode) {
        return Optional.ofNullable(data.get(Barang.kunciDari(kode)));
    }

    @Override
    public void tambah(Barang barang) {
        Objects.requireNonNull(barang, "barang");
        if (data.containsKey(barang.getKunci())) {
            throw new IllegalStateException("Kode sudah ada: " + barang.getKode());
        }
        data.put(barang.getKunci(), barang);
    }

    @Override
    public void ubah(Barang barang) {
        Objects.requireNonNull(barang, "barang");
        if (!data.containsKey(barang.getKunci())) {
            throw new IllegalStateException("Kode tidak ditemukan: " + barang.getKode());
        }
        data.put(barang.getKunci(), barang); // posisi urutan tetap
    }

    @Override
    public boolean hapus(String kode) {
        return data.remove(Barang.kunciDari(kode)) != null;
    }
}
