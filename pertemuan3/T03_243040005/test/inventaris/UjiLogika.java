package inventaris;

import inventaris.dao.BarangDaoMemori;
import inventaris.model.Barang;
import inventaris.service.BarangService;
import inventaris.service.Masukan;
import inventaris.service.ValidasiException;
import inventaris.service.ValidasiException.Bidang;
import inventaris.ui.BarangTableModel;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.JTable;
import javax.swing.RowSorter;
import javax.swing.SortOrder;
import javax.swing.event.TableModelEvent;

/**
 * Uji otomatis logika (tanpa JUnit, tanpa jendela). Jalankan dari folder proyek:
 *   java -cp out inventaris.UjiLogika
 * Hasil ditulis ke bukti-uji/hasil-uji-logika.txt.
 */
public class UjiLogika {

    interface Aksi { void jalankan() throws Exception; }

    private static final List<String> log = new ArrayList<>();
    private static int total = 0;
    private static int gagal = 0;

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");

        ujiBarang();
        ujiMasukan();
        ujiService();
        ujiTableModel();
        ujiSortingDanIndeks();

        String ringkas = "RINGKASAN: " + (total - gagal) + " dari " + total + " pemeriksaan lulus"
                + (gagal == 0 ? "." : ", " + gagal + " GAGAL.");
        log.add("");
        log.add(ringkas);
        for (String s : log) {
            System.out.println(s);
        }
        simpan();
        System.exit(gagal == 0 ? 0 : 1);
    }

    // ------------------------------------------------------------------ Barang

    private static void ujiBarang() {
        bagian("A. Model Barang dan perhitungan nilai persediaan");
        Barang b = new Barang("  ELK-001 ", "  Mouse  ", " Elektronik ", 25, new BigDecimal("185000"));
        cek("Spasi tepi pada kode/nama/kategori dipangkas", b.getKode().equals("ELK-001")
                && b.getNama().equals("Mouse") && b.getKategori().equals("Elektronik"));
        cek("Nilai persediaan 25 x 185000 = 4625000.00", b.getNilaiPersediaan().compareTo(new BigDecimal("4625000")) == 0);
        Barang c = new Barang("X", "Lampu", "Perabot", 3, new BigDecimal("99500.50"));
        cek("Nilai persediaan desimal 3 x 99500.50 = 298501.50", c.getNilaiPersediaan().compareTo(new BigDecimal("298501.50")) == 0);
        Barang nol1 = new Barang("N1", "Stok kosong", "Perabot", 0, new BigDecimal("99500.50"));
        Barang nol2 = new Barang("N2", "Gratis", "Perabot", 50, BigDecimal.ZERO);
        cek("Batas bawah: jumlah 0 atau harga 0 diterima, nilai persediaan 0",
                nol1.getNilaiPersediaan().signum() == 0 && nol2.getNilaiPersediaan().signum() == 0);
        cek("Dua barang berkode sama (beda huruf besar/kecil) dianggap identik",
                new Barang("abc", "A", "K", 1, BigDecimal.ONE).equals(new Barang("ABC", "B", "K", 2, BigDecimal.TEN)));
        tolakIAE("Konstruktor menolak kode kosong", () -> new Barang("  ", "N", "K", 1, BigDecimal.ONE));
        tolakIAE("Konstruktor menolak nama kosong", () -> new Barang("K1", " ", "K", 1, BigDecimal.ONE));
        tolakIAE("Konstruktor menolak kategori kosong", () -> new Barang("K1", "N", "", 1, BigDecimal.ONE));
        tolakIAE("Konstruktor menolak jumlah negatif", () -> new Barang("K1", "N", "K", -1, BigDecimal.ONE));
        tolakIAE("Konstruktor menolak harga negatif", () -> new Barang("K1", "N", "K", 1, new BigDecimal("-0.01")));
        tolakIAE("Konstruktor menolak harga null", () -> new Barang("K1", "N", "K", 1, null));
        tolakIAE("Konstruktor menolak harga lebih dari 2 desimal", () -> new Barang("K1", "N", "K", 1, new BigDecimal("1.234")));
        tolakIAE("Konstruktor menolak kode mengandung spasi", () -> new Barang("K 1", "N", "K", 1, BigDecimal.ONE));
    }

    // ----------------------------------------------------------------- Masukan

    private static void ujiMasukan() throws Exception {
        bagian("B. Validasi dan konversi masukan teks");
        cek("Jumlah \" 7 \" -> 7", Masukan.bacaJumlah(" 7 ") == 7);
        cek("Jumlah \"0\" diterima (batas bawah)", Masukan.bacaJumlah("0") == 0);
        cek("Jumlah \"007\" -> 7", Masukan.bacaJumlah("007") == 7);
        tolak("Jumlah kosong ditolak", Bidang.JUMLAH, "wajib", () -> Masukan.bacaJumlah(""));
        tolak("Jumlah \"-1\" ditolak (negatif)", Bidang.JUMLAH, "negatif", () -> Masukan.bacaJumlah("-1"));
        tolak("Jumlah \"-0\" ditolak (tanda minus)", Bidang.JUMLAH, "negatif", () -> Masukan.bacaJumlah("-0"));
        tolak("Jumlah \"dua puluh\" ditolak (bukan angka)", Bidang.JUMLAH, "bilangan bulat", () -> Masukan.bacaJumlah("dua puluh"));
        tolak("Jumlah \"3.5\" ditolak (desimal)", Bidang.JUMLAH, "bilangan bulat", () -> Masukan.bacaJumlah("3.5"));
        tolak("Jumlah \"1e3\" ditolak (notasi ilmiah)", Bidang.JUMLAH, "bilangan bulat", () -> Masukan.bacaJumlah("1e3"));
        tolak("Jumlah \"+5\" ditolak", Bidang.JUMLAH, "bilangan bulat", () -> Masukan.bacaJumlah("+5"));
        tolak("Jumlah 99999999999 ditolak (melebihi int)", Bidang.JUMLAH, "terlalu besar", () -> Masukan.bacaJumlah("99999999999"));

        cek("Harga \"15000\" -> 15000", Masukan.bacaHarga("15000").compareTo(new BigDecimal("15000")) == 0);
        cek("Harga \"15000.50\" -> 15000.50", Masukan.bacaHarga("15000.50").compareTo(new BigDecimal("15000.50")) == 0);
        cek("Harga \"15000,5\" (koma desimal) -> 15000.5", Masukan.bacaHarga("15000,5").compareTo(new BigDecimal("15000.5")) == 0);
        cek("Harga \"0\" diterima (batas bawah)", Masukan.bacaHarga("0").signum() == 0);
        tolak("Harga kosong ditolak", Bidang.HARGA, "wajib", () -> Masukan.bacaHarga("   "));
        tolak("Harga \"-1000\" ditolak (negatif)", Bidang.HARGA, "negatif", () -> Masukan.bacaHarga("-1000"));
        tolak("Harga \"abc\" ditolak (bukan angka)", Bidang.HARGA, "angka", () -> Masukan.bacaHarga("abc"));
        tolak("Harga \"NaN\" ditolak", Bidang.HARGA, "angka", () -> Masukan.bacaHarga("NaN"));
        tolak("Harga \"Infinity\" ditolak", Bidang.HARGA, "angka", () -> Masukan.bacaHarga("Infinity"));
        tolak("Harga \"1e3\" ditolak", Bidang.HARGA, "angka", () -> Masukan.bacaHarga("1e3"));
        tolak("Harga \"15.000\" ditolak (tidak salah dibaca 15)", Bidang.HARGA, "pemisah ribuan", () -> Masukan.bacaHarga("15.000"));
        tolak("Harga \"Rp 5000\" ditolak", Bidang.HARGA, "angka", () -> Masukan.bacaHarga("Rp 5000"));
        tolak("Harga 13 digit ditolak (terlalu besar)", Bidang.HARGA, "terlalu besar", () -> Masukan.bacaHarga("1000000000000"));

        tolak("Kode kosong ditolak", Bidang.KODE, "wajib", () -> Masukan.bacaKode(""));
        tolak("Kode spasi saja ditolak", Bidang.KODE, "wajib", () -> Masukan.bacaKode("     "));
        tolak("Kode berspasi ditolak", Bidang.KODE, "tanpa spasi", () -> Masukan.bacaKode("ELK 9"));
        tolak("Kode 21 karakter ditolak", Bidang.KODE, "maksimal", () -> Masukan.bacaKode("ABCDEFGHIJKLMNOPQRSTU"));
        tolak("Nama kosong ditolak", Bidang.NAMA, "wajib", () -> Masukan.bacaNama("  "));
        tolak("Kategori kosong ditolak", Bidang.KATEGORI, "wajib", () -> Masukan.bacaKategori(null));
        Barang ok = Masukan.bacaBarang("BRG-9", "Nama", "Kat", "4", "2500");
        cek("bacaBarang valid menghasilkan Barang berisi nilai persediaan 10000", ok.getNilaiPersediaan().compareTo(new BigDecimal("10000")) == 0);
    }

    // ----------------------------------------------------------------- Service

    private static void ujiService() throws Exception {
        bagian("C. BarangService: kode unik, tambah, ubah, hapus");
        BarangService s = new BarangService(new BarangDaoMemori());
        DataContoh.muat(s);
        cek("Data contoh memuat minimal 10 barang (13)", s.jumlahBarang() >= 10 && s.jumlahBarang() == 13);
        cek("Data contoh memakai tepat 3 kategori", s.daftarKategori().size() == 3);
        BigDecimal awal = s.totalNilaiPersediaan();
        cek("Total nilai persediaan awal = jumlah semua (jumlah x harga)", awal.compareTo(hitungManual(s)) == 0);

        s.tambah(Masukan.bacaBarang("ELK-005", "Webcam", "Elektronik", "9", "425000"));
        cek("Tambah barang valid: jumlah barang 14", s.jumlahBarang() == 14);
        cek("Total bertambah tepat 9 x 425000 = 3825000",
                s.totalNilaiPersediaan().subtract(awal).compareTo(new BigDecimal("3825000")) == 0);

        tolak("Tambah kode duplikat persis ditolak", Bidang.KODE, "sudah dipakai",
                () -> s.tambah(Masukan.bacaBarang("ELK-001", "Duplikat", "Elektronik", "1", "1")));
        tolak("Tambah kode duplikat beda huruf (elk-001) ditolak", Bidang.KODE, "sudah dipakai",
                () -> s.tambah(Masukan.bacaBarang("elk-001", "Duplikat", "Elektronik", "1", "1")));
        tolak("Tambah kode duplikat dengan spasi tepi ditolak", Bidang.KODE, "sudah dipakai",
                () -> s.tambah(Masukan.bacaBarang("  ELK-001  ", "Duplikat", "Elektronik", "1", "1")));
        cek("Setelah penolakan duplikat, jumlah barang tetap 14", s.jumlahBarang() == 14);

        BigDecimal sebelumUbah = s.totalNilaiPersediaan();
        s.ubah(Masukan.bacaBarang("PRB-002", "Meja Lipat Aluminium", "Perabot", "20", "350000"));
        cek("Ubah: total berubah sebesar (20x350000) - (15x320000) = 2200000",
                s.totalNilaiPersediaan().subtract(sebelumUbah).compareTo(new BigDecimal("2200000")) == 0);
        cek("Ubah tidak menambah/mengurangi jumlah barang", s.jumlahBarang() == 14);
        cek("Ubah mempertahankan posisi urutan (PRB-002 tetap di urutan ke-11)",
                s.daftar().get(10).getKode().equals("PRB-002"));
        tolak("Ubah barang yang tidak ada ditolak", Bidang.PILIHAN, "tidak ditemukan",
                () -> s.ubah(Masukan.bacaBarang("TIDAK-ADA", "N", "K", "1", "1")));

        BigDecimal sebelumHapus = s.totalNilaiPersediaan();
        s.hapus("atk-003");
        cek("Hapus (kode beda huruf) berhasil: jumlah barang 13", s.jumlahBarang() == 13);
        cek("Hapus: total turun sebesar 36 x 9500 = 342000",
                sebelumHapus.subtract(s.totalNilaiPersediaan()).compareTo(new BigDecimal("342000")) == 0);
        tolak("Hapus barang yang sudah tidak ada ditolak", Bidang.PILIHAN, "tidak ditemukan", () -> s.hapus("ATK-003"));
        List<Barang> salinan = s.daftar();
        salinan.clear();
        cek("Daftar dari service adalah salinan (mengosongkannya tidak merusak data)", s.jumlahBarang() == 13);
    }

    private static BigDecimal hitungManual(BarangService s) {
        BigDecimal t = BigDecimal.ZERO;
        for (Barang b : s.daftar()) {
            t = t.add(b.getHarga().multiply(new BigDecimal(b.getJumlah())));
        }
        return t;
    }

    // -------------------------------------------------------------- TableModel

    private static void ujiTableModel() throws Exception {
        bagian("D. BarangTableModel: kolom, tipe, sinkronisasi");
        BarangService s = new BarangService(new BarangDaoMemori());
        DataContoh.muat(s);
        BarangTableModel m = new BarangTableModel();
        final int[] peristiwa = {0};
        m.addTableModelListener(e -> {
            if (e.getType() == TableModelEvent.UPDATE && e.getFirstRow() == 0 && e.getLastRow() == Integer.MAX_VALUE) {
                peristiwa[0]++;
            }
        });
        cek("Model kosong: tipe kolom tetap tersedia (tidak bergantung baris pertama)",
                m.getRowCount() == 0 && m.getColumnClass(3) == Integer.class && m.getColumnClass(5) == BigDecimal.class);
        m.setData(s.daftar());
        cek("setData memberi tahu JTable (fireTableDataChanged)", peristiwa[0] == 1);
        cek("Model punya 6 kolom: Kode, Nama Barang, Kategori, Jumlah, Harga, Nilai Persediaan",
                m.getColumnCount() == 6 && m.getColumnName(0).equals("Kode") && m.getColumnName(5).equals("Nilai Persediaan"));
        cek("Tipe kolom: String, String, String, Integer, BigDecimal, BigDecimal",
                m.getColumnClass(0) == String.class && m.getColumnClass(1) == String.class && m.getColumnClass(2) == String.class
                && m.getColumnClass(3) == Integer.class && m.getColumnClass(4) == BigDecimal.class && m.getColumnClass(5) == BigDecimal.class);
        cek("Jumlah baris model = 13", m.getRowCount() == 13);
        boolean nilaiOk = true;
        for (int i = 0; i < m.getRowCount(); i++) {
            BigDecimal j = new BigDecimal((Integer) m.getValueAt(i, 3));
            nilaiOk &= ((BigDecimal) m.getValueAt(i, 5)).compareTo(j.multiply((BigDecimal) m.getValueAt(i, 4))) == 0;
        }
        cek("Kolom Nilai Persediaan = Jumlah x Harga di semua baris", nilaiOk);
        boolean tanpaEdit = true;
        for (int c = 0; c < 6; c++) {
            tanpaEdit &= !m.isCellEditable(0, c);
        }
        cek("Semua sel tidak dapat diedit langsung", tanpaEdit);
        cek("cariBarisModel menemukan kode (tidak peka huruf besar/kecil)", m.cariBarisModel("prb-002") == 10 && m.cariBarisModel("XXX") == -1);
        tolakIAE("setData(null) ditolak", () -> m.setData(null));
        tolakIAE("setData dengan elemen null ditolak", () -> m.setData(Arrays.asList((Barang) null)));

        s.tambah(Masukan.bacaBarang("ELK-005", "Webcam", "Elektronik", "9", "425000"));
        m.setData(s.daftar());
        cek("Setelah tambah di service + muat ulang, model berisi 14 baris dan baris terakhir ELK-005",
                m.getRowCount() == 14 && m.getBarang(13).getKode().equals("ELK-005") && peristiwa[0] == 2);
        s.ubah(Masukan.bacaBarang("ELK-005", "Webcam", "Elektronik", "10", "400000"));
        m.setData(s.daftar());
        cek("Setelah ubah, nilai persediaan di model = 10 x 400000 = 4000000",
                ((BigDecimal) m.getValueAt(13, 5)).compareTo(new BigDecimal("4000000")) == 0);
        s.hapus("ELK-005");
        m.setData(s.daftar());
        cek("Setelah hapus, model kembali 13 baris", m.getRowCount() == 13 && m.cariBarisModel("ELK-005") == -1);
    }

    // ---------------------------------------------- Sorting dan indeks view/model

    private static void ujiSortingDanIndeks() throws Exception {
        bagian("E. Sorting numerik dan konversi indeks view ke model (Modul 10)");
        BarangService s = new BarangService(new BarangDaoMemori());
        s.tambah(new Barang("K-1", "Buku", "ATK", 100, new BigDecimal("1000")));
        s.tambah(new Barang("K-2", "Pensil", "ATK", 20, new BigDecimal("500")));
        s.tambah(new Barang("K-3", "Penghapus", "ATK", 3, new BigDecimal("250")));
        BarangTableModel m = new BarangTableModel();
        m.setData(s.daftar());
        JTable t = new JTable(m);
        t.setAutoCreateRowSorter(true);

        t.getRowSorter().toggleSortOrder(BarangTableModel.KOL_JUMLAH);
        int[] urut = {(Integer) t.getValueAt(0, 3), (Integer) t.getValueAt(1, 3), (Integer) t.getValueAt(2, 3)};
        cek("Sorting Jumlah naik untuk 100, 20, 3 menghasilkan 3, 20, 100 (numerik, bukan teks)",
                Arrays.equals(urut, new int[]{3, 20, 100}));
        t.getRowSorter().toggleSortOrder(BarangTableModel.KOL_JUMLAH);
        cek("Klik header lagi: urutan turun 100, 20, 3",
                (Integer) t.getValueAt(0, 3) == 100 && (Integer) t.getValueAt(2, 3) == 3);

        t.getRowSorter().setSortKeys(java.util.Collections.singletonList(
                new RowSorter.SortKey(BarangTableModel.KOL_JUMLAH, SortOrder.ASCENDING)));
        t.setRowSelectionInterval(0, 0); // baris pertama yang terlihat
        int barisView = t.getSelectedRow();
        int barisModel = t.convertRowIndexToModel(barisView);
        cek("Baris view 0 setelah sorting = indeks model 2 (K-3 Penghapus)", barisView == 0 && barisModel == 2);
        cek("Dengan konversi indeks, barang terpilih benar (K-3)", m.getBarang(barisModel).getKode().equals("K-3"));
        cek("Tanpa konversi (m.getBarang(barisView)) salah baris (K-1) -> inilah risiko yang dicegah",
                m.getBarang(barisView).getKode().equals("K-1"));
        t.clearSelection();
        cek("Tanpa pilihan, getSelectedRow() = -1 (operasi harus ditolak)", t.getSelectedRow() == -1);
        cek("editCellAt pada sel (klik dua kali) tidak memulai edit", !t.editCellAt(0, 1));
        cek("convertRowIndexToView(model 2) = 0 pada urutan menaik", t.convertRowIndexToView(2) == 0);
    }

    // --------------------------------------------------------------- pembantu

    private static void bagian(String judul) {
        log.add("");
        log.add("== " + judul + " ==");
    }

    private static void cek(String nama, boolean kondisi) {
        total++;
        if (!kondisi) {
            gagal++;
        }
        log.add((kondisi ? "[LULUS] " : "[GAGAL] ") + nama);
    }

    private static void tolak(String nama, Bidang bidang, String fragmen, Aksi aksi) {
        total++;
        String hasil;
        boolean ok = false;
        try {
            aksi.jalankan();
            hasil = "tidak ada penolakan";
        } catch (ValidasiException e) {
            ok = e.getBidang() == bidang && e.getMessage().toLowerCase().contains(fragmen.toLowerCase());
            hasil = e.getBidang() + ": " + e.getMessage().replace('\n', ' ');
        } catch (Exception e) {
            hasil = "pengecualian lain: " + e;
        }
        if (!ok) {
            gagal++;
        }
        log.add((ok ? "[LULUS] " : "[GAGAL] ") + nama + "  -> pesan: " + hasil);
    }

    private static void tolakIAE(String nama, Runnable r) {
        total++;
        boolean ok = false;
        String hasil;
        try {
            r.run();
            hasil = "tidak ada penolakan";
        } catch (IllegalArgumentException e) {
            ok = true;
            hasil = e.getMessage();
        }
        if (!ok) {
            gagal++;
        }
        log.add((ok ? "[LULUS] " : "[GAGAL] ") + nama + "  -> " + hasil);
    }

    private static void simpan() throws IOException {
        Path folder = Paths.get("bukti-uji");
        Files.createDirectories(folder);
        Files.write(folder.resolve("hasil-uji-logika.txt"), log, StandardCharsets.UTF_8);
    }
}
