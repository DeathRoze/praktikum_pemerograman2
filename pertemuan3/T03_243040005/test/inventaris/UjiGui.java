package inventaris;

import inventaris.dao.BarangDaoMemori;
import inventaris.model.Barang;
import inventaris.service.BarangService;
import inventaris.ui.BarangTableModel;
import inventaris.ui.DialogSwing;
import inventaris.ui.InventarisFrame;
import inventaris.ui.InventarisPanel;
import inventaris.ui.Pemberitahuan;
import inventaris.ui.Tampilan;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.plaf.metal.MetalLookAndFeel;
import javax.swing.text.JTextComponent;

/**
 * Uji antarmuka otomatis (tanpa layar). Memakai InventarisPanel yang sama dengan
 * aplikasi, mengisi form dan menekan tombol lewat API Swing, lalu menggambar
 * panel ke berkas PNG. Dialog tidak dibuka sungguhan: Pemberitahuan diganti
 * DialogUji yang mencatat pesan dan menggambar isi dialog di atas panel.
 *
 * Jalankan dari folder proyek:  java -cp out inventaris.UjiGui
 * Keluaran: bukti-uji/screenshots/*.png, hasil-uji-gui.tsv, hasil-uji-gui.txt.
 */
public class UjiGui {

    private static final Path FOLDER = Paths.get("bukti-uji");
    private static final Path GAMBAR = FOLDER.resolve("screenshots");
    private static final List<String[]> HASIL = new ArrayList<>();

    private static BarangService service;
    private static InventarisPanel panel;
    private static DialogUji dialog;
    private static JTable tabel;
    private static BarangTableModel model;
    private static int gagal = 0;

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        Files.createDirectories(GAMBAR);
        UIManager.setLookAndFeel(new MetalLookAndFeel());

        service = new BarangService(new BarangDaoMemori());
        DataContoh.muat(service);
        dialog = new DialogUji();
        SwingUtilities.invokeAndWait(() -> {
            panel = new InventarisPanel(service, dialog);
            Dimension pref = panel.getPreferredSize();
            panel.setSize(Math.max(pref.width, 1000), pref.height);
            tataLetak(panel);
        });
        tabel = (JTable) cari(panel, "tabelBarang");
        model = (BarangTableModel) tabel.getModel();

        g01TampilanAwal();
        g02Tambah();
        g03PilihBaris();
        g04PilihSetelahSorting();
        g05Ubah();
        g06dan07Hapus();
        g08KodeDuplikat();
        g09KodeKosong();
        g10JumlahNegatif();
        g11JumlahBukanAngka();
        g12HargaNegatif();
        g13HargaBukanAngka();
        g14UbahTanpaPilihan();
        g15HapusTanpaPilihan();
        g16Bersihkan();
        g17SelTidakBisaDiedit();

        tulisHasil();
        System.out.println("Selesai: " + (HASIL.size() - gagal) + " dari " + HASIL.size() + " skenario antarmuka lulus.");
        System.exit(gagal == 0 ? 0 : 1);
    }

    // --------------------------------------------------------------- skenario

    private static void g01TampilanAwal() throws Exception {
        int n = model.getRowCount();
        Set<String> kategori = new HashSet<>();
        boolean nilaiOk = true;
        for (int i = 0; i < n; i++) {
            Barang b = model.getBarang(i);
            kategori.add(b.getKategori().toLowerCase());
            nilaiOk &= model.getValueAt(i, BarangTableModel.KOL_NILAI).equals(b.getHarga().multiply(BigDecimal.valueOf(b.getJumlah())));
        }
        boolean totalOk = totalLabelBenar();
        String gambar = "01-tampilan-awal.png";
        foto(gambar, null, 0);
        catat("G01", "Tampilan awal dengan data contoh",
                "Aplikasi dibuka; tabel memuat minimal 10 barang dari 3 kategori; kolom Nilai Persediaan = Jumlah x Harga; total di status bar benar",
                n + " barang, " + kategori.size() + " kategori; nilai persediaan semua baris benar: " + nilaiOk + "; label total sesuai: " + totalOk
                        + " (" + teks("lblTotal") + ")",
                n >= 10 && kategori.size() == 3 && nilaiOk && totalOk, gambar);
    }

    private static void g02Tambah() throws Exception {
        int sebelum = model.getRowCount();
        BigDecimal totalSebelum = service.totalNilaiPersediaan();
        isiForm("ELK-005", "Webcam Full HD", "Elektronik", "9", "425000");
        String gambarForm = "02a-form-terisi-sebelum-tambah.png";
        foto(gambarForm, null, 215);
        klik("btnTambah");
        int sesudah = model.getRowCount();
        int idx = model.cariBarisModel("ELK-005");
        boolean ada = idx >= 0 && model.getBarang(idx).getNilaiPersediaan().compareTo(new BigDecimal("3825000")) == 0;
        boolean totalOk = totalLabelBenar() && service.totalNilaiPersediaan().subtract(totalSebelum).compareTo(new BigDecimal("3825000")) == 0;
        boolean formKosong = teks("tfKode").isEmpty() && teks("tfNama").isEmpty() && teks("tfJumlah").isEmpty() && teks("tfHarga").isEmpty();
        String gambar = "02-tambah-berhasil.png";
        foto(gambar, null, 0);
        catat("G02", "Tambah barang valid",
                "Isi ELK-005 / Webcam Full HD / Elektronik / 9 / 425000 lalu Tambah: baris baru muncul di tabel, nilai persediaan 3.825.000, total bertambah, form dikosongkan",
                "Baris " + sebelum + " -> " + sesudah + "; ELK-005 nilai persediaan " + (idx >= 0 ? Tampilan.rupiah(model.getBarang(idx).getNilaiPersediaan()) : "tidak ada")
                        + "; total " + Tampilan.rupiah(totalSebelum) + " -> " + Tampilan.rupiah(service.totalNilaiPersediaan()) + "; form kosong: " + formKosong
                        + "; status: " + teks("lblStatus"),
                sesudah == sebelum + 1 && ada && totalOk && formKosong, gambarForm + ", " + gambar);
    }

    private static void g03PilihBaris() throws Exception {
        pilihKode("PRB-002");
        Barang b = model.getBarang(model.cariBarisModel("PRB-002"));
        boolean sama = teks("tfKode").equals(b.getKode()) && teks("tfNama").equals(b.getNama())
                && teksKategori().equals(b.getKategori()) && teks("tfJumlah").equals(String.valueOf(b.getJumlah()))
                && teks("tfHarga").equals("320000");
        boolean terkunci = !((JTextComponent) cari(panel, "tfKode")).isEditable();
        String gambar = "03-pilih-baris-ke-form.png";
        foto(gambar, null, 0);
        catat("G03", "Pilih baris -> data masuk ke form",
                "Klik baris PRB-002: kelima kolom form terisi sesuai baris; kode terkunci (mode ubah)",
                "Form: kode=" + teks("tfKode") + ", nama=" + teks("tfNama") + ", kategori=" + teksKategori() + ", jumlah=" + teks("tfJumlah")
                        + ", harga=" + teks("tfHarga") + "; kode terkunci: " + terkunci + "; " + teks("lblMode"),
                sama && terkunci, gambar);
    }

    private static void g04PilihSetelahSorting() throws Exception {
        klik("btnBersihkan");
        edt(() -> tabel.getRowSorter().toggleSortOrder(BarangTableModel.KOL_JUMLAH));   // urut menaik
        edt(() -> tabel.setRowSelectionInterval(0, 0));                                 // baris pertama yang terlihat
        final int[] idx = new int[2];
        edt(() -> {
            idx[0] = tabel.getSelectedRow();
            idx[1] = tabel.convertRowIndexToModel(idx[0]);
        });
        Barang benar = model.getBarang(idx[1]);
        boolean formBenar = teks("tfKode").equals(benar.getKode());
        List<Integer> kolomJumlah = new ArrayList<>();
        edt(() -> {
            for (int i = 0; i < tabel.getRowCount(); i++) {
                kolomJumlah.add((Integer) tabel.getValueAt(i, BarangTableModel.KOL_JUMLAH));
            }
        });
        boolean menaik = true;
        for (int i = 1; i < kolomJumlah.size(); i++) {
            menaik &= kolomJumlah.get(i - 1) <= kolomJumlah.get(i);
        }
        String gambar = "04-sorting-lalu-pilih-baris.png";
        foto(gambar, null, 0);
        catat("G04", "Sorting kolom Jumlah lalu pilih baris (indeks view != indeks model)",
                "Klik header Jumlah (urut menaik, numerik); pilih baris tampilan pertama: form berisi barang yang terlihat di baris itu, bukan baris model ke-0",
                "Urutan Jumlah: " + kolomJumlah + " (menaik numerik: " + menaik + "); baris view " + idx[0] + " = baris model " + idx[1]
                        + " (" + benar.getKode() + "); kode di form: " + teks("tfKode"),
                menaik && idx[1] != idx[0] && formBenar, gambar);
        edt(() -> tabel.getRowSorter().setSortKeys(null));  // kembalikan urutan awal
        klik("btnBersihkan");
    }

    private static void g05Ubah() throws Exception {
        pilihKode("PRB-002");
        Barang lama = model.getBarang(model.cariBarisModel("PRB-002"));
        BigDecimal totalSebelum = service.totalNilaiPersediaan();
        isiFormTanpaKode("Meja Lipat Aluminium", "Perabot", "20", "350000");
        klik("btnUbah");
        Barang baru = model.getBarang(model.cariBarisModel("PRB-002"));
        boolean nilaiOk = baru.getNilaiPersediaan().compareTo(new BigDecimal("7000000")) == 0;
        boolean totalOk = totalLabelBenar()
                && service.totalNilaiPersediaan().subtract(totalSebelum).compareTo(new BigDecimal("2200000")) == 0;
        boolean tetapTerpilih = tabel.getSelectedRow() >= 0 && teks("tfKode").equals("PRB-002") && teks("tfNama").equals("Meja Lipat Aluminium");
        String gambar = "05-ubah-berhasil.png";
        foto(gambar, null, 0);
        catat("G05", "Ubah barang terpilih",
                "Ubah PRB-002: nama 'Meja Lipat Aluminium', jumlah 15 -> 20, harga 320000 -> 350000; tabel, nilai persediaan (4.800.000 -> 7.000.000), dan total ikut berubah",
                "PRB-002: " + lama.getNama() + ", " + lama.getJumlah() + " x " + Tampilan.rupiah(lama.getHarga()) + " = " + Tampilan.rupiah(lama.getNilaiPersediaan())
                        + "  ->  " + baru.getNama() + ", " + baru.getJumlah() + " x " + Tampilan.rupiah(baru.getHarga()) + " = " + Tampilan.rupiah(baru.getNilaiPersediaan())
                        + "; total berubah " + Tampilan.rupiah(totalSebelum) + " -> " + Tampilan.rupiah(service.totalNilaiPersediaan())
                        + "; baris tetap terpilih: " + tetapTerpilih,
                nilaiOk && totalOk && tetapTerpilih && model.getRowCount() == 14, gambar);
    }

    private static void g06dan07Hapus() throws Exception {
        klik("btnBersihkan");
        pilihKode("ATK-003");
        int sebelum = model.getRowCount();
        BigDecimal totalSebelum = service.totalNilaiPersediaan();

        // 1) konfirmasi lalu Batal
        String gambarDialog = "06-konfirmasi-hapus.png";
        String pesan = klikDenganDialog("btnHapus", gambarDialog, true, false);
        boolean konfirmasi = "konfirmasi".equals(dialog.jenisTerakhir);
        boolean tetap = model.getRowCount() == sebelum && model.cariBarisModel("ATK-003") >= 0;
        catat("G06", "Hapus dengan konfirmasi - dibatalkan",
                "Pilih ATK-003 lalu Hapus: muncul dialog konfirmasi; tekan Batal -> data tidak berubah",
                "Dialog konfirmasi muncul dengan teks: \"" + ringkas(pesan) + "\"; setelah Batal baris tetap " + model.getRowCount()
                        + " dan ATK-003 masih ada: " + tetap + "; status: " + teks("lblStatus"),
                konfirmasi && tetap && pesan.contains("ATK-003"), gambarDialog);

        // 2) konfirmasi lalu Ya
        pilihKode("ATK-003");
        klikDenganDialog("btnHapus", null, true, true);
        boolean hilang = model.getRowCount() == sebelum - 1 && model.cariBarisModel("ATK-003") < 0;
        boolean totalOk = totalLabelBenar()
                && totalSebelum.subtract(service.totalNilaiPersediaan()).compareTo(new BigDecimal("342000")) == 0;
        boolean formKosong = teks("tfKode").isEmpty() && tabel.getSelectedRow() == -1;
        String gambar = "07-hapus-berhasil.png";
        foto(gambar, null, 0);
        catat("G07", "Hapus dengan konfirmasi - disetujui",
                "Pilih ATK-003, Hapus, tekan 'Ya, hapus': baris hilang, total turun 342.000 (36 x 9.500), form dikosongkan",
                "Baris " + sebelum + " -> " + model.getRowCount() + "; ATK-003 hilang: " + hilang + "; total " + Tampilan.rupiah(totalSebelum)
                        + " -> " + Tampilan.rupiah(service.totalNilaiPersediaan()) + "; form kosong & tanpa pilihan: " + formKosong
                        + "; status: " + teks("lblStatus"),
                hilang && totalOk && formKosong, gambar);
    }

    private static void g08KodeDuplikat() throws Exception {
        klik("btnBersihkan");
        int sebelum = model.getRowCount();
        isiForm("ELK-001", "Mouse Duplikat", "Elektronik", "5", "100000");
        String gambar = "08-kode-duplikat-ditolak.png";
        String pesan = klikDenganDialog("btnTambah", gambar, true, false);
        boolean tetap = model.getRowCount() == sebelum;
        klik("btnBersihkan");
        isiForm("elk-001", "Mouse Duplikat", "Elektronik", "5", "100000");
        String pesan2 = klikDenganDialog("btnTambah", null, true, false);
        boolean tetap2 = model.getRowCount() == sebelum;
        catat("G08", "Kode duplikat ditolak",
                "Tambah dengan kode ELK-001 (sudah ada) ditolak dengan pesan jelas; varian 'elk-001' (beda huruf) juga ditolak; jumlah baris tidak berubah",
                "Pesan: \"" + ringkas(pesan) + "\"; varian huruf kecil: \"" + ringkas(pesan2) + "\"; jumlah baris tetap " + model.getRowCount(),
                tetap && tetap2 && pesan.contains("sudah dipakai") && pesan2.contains("sudah dipakai"), gambar);
    }

    private static void g09KodeKosong() throws Exception {
        klik("btnBersihkan");
        int sebelum = model.getRowCount();
        isiForm("", "Barang Tanpa Kode", "Elektronik", "5", "100000");
        String gambar = "09-kode-kosong-ditolak.png";
        String p1 = klikDenganDialog("btnTambah", gambar, true, false);
        klik("btnBersihkan");
        isiForm("     ", "Barang Kode Spasi", "Elektronik", "5", "100000");
        String p2 = klikDenganDialog("btnTambah", null, true, false);
        klik("btnBersihkan");
        isiForm("TES-1", "", "Elektronik", "5", "100000");
        String p3 = klikDenganDialog("btnTambah", null, true, false);
        klik("btnBersihkan");
        isiForm("TES-1", "Nama ada", "", "5", "100000");
        String p4 = klikDenganDialog("btnTambah", null, true, false);
        boolean tetap = model.getRowCount() == sebelum;
        catat("G09", "Kode kosong (dan isian wajib kosong) ditolak",
                "Tambah dengan kode kosong ditolak; varian: kode hanya spasi, nama kosong, kategori kosong; tidak ada baris baru",
                "Kode kosong: \"" + ringkas(p1) + "\"; kode spasi: \"" + ringkas(p2) + "\"; nama kosong: \"" + ringkas(p3)
                        + "\"; kategori kosong: \"" + ringkas(p4) + "\"; jumlah baris tetap " + model.getRowCount(),
                tetap && p1.contains("wajib") && p2.contains("wajib") && p3.contains("wajib") && p4.contains("wajib"), gambar);
    }

    private static void g10JumlahNegatif() throws Exception {
        klik("btnBersihkan");
        int sebelum = model.getRowCount();
        isiForm("TES-2", "Barang Uji", "Elektronik", "-5", "100000");
        String gambar = "10-jumlah-negatif-ditolak.png";
        String p = klikDenganDialog("btnTambah", gambar, true, false);
        catat("G10", "Jumlah negatif ditolak",
                "Tambah dengan jumlah -5 ditolak; tidak ada baris baru",
                "Pesan: \"" + ringkas(p) + "\"; jumlah baris tetap " + model.getRowCount(),
                p.contains("negatif") && model.getRowCount() == sebelum, gambar);
    }

    private static void g11JumlahBukanAngka() throws Exception {
        klik("btnBersihkan");
        int sebelum = model.getRowCount();
        isiForm("TES-3", "Barang Uji", "Elektronik", "dua puluh", "100000");
        String gambar = "11-jumlah-bukan-angka-ditolak.png";
        String p = klikDenganDialog("btnTambah", gambar, true, false);
        klik("btnBersihkan");
        isiForm("TES-3", "Barang Uji", "Elektronik", "3.5", "100000");
        String p2 = klikDenganDialog("btnTambah", null, true, false);
        catat("G11", "Jumlah bukan angka / bukan bilangan bulat ditolak",
                "Tambah dengan jumlah 'dua puluh' ditolak; varian '3.5' (desimal) juga ditolak; tidak ada baris baru",
                "'dua puluh': \"" + ringkas(p) + "\"; '3.5': \"" + ringkas(p2) + "\"; jumlah baris tetap " + model.getRowCount(),
                p.contains("bilangan bulat") && p2.contains("bilangan bulat") && model.getRowCount() == sebelum, gambar);
    }

    private static void g12HargaNegatif() throws Exception {
        klik("btnBersihkan");
        int sebelum = model.getRowCount();
        isiForm("TES-4", "Barang Uji", "Elektronik", "5", "-1000");
        String gambar = "12-harga-negatif-ditolak.png";
        String p = klikDenganDialog("btnTambah", gambar, true, false);
        catat("G12", "Harga negatif ditolak",
                "Tambah dengan harga -1000 ditolak; tidak ada baris baru",
                "Pesan: \"" + ringkas(p) + "\"; jumlah baris tetap " + model.getRowCount(),
                p.contains("negatif") && model.getRowCount() == sebelum, gambar);
    }

    private static void g13HargaBukanAngka() throws Exception {
        klik("btnBersihkan");
        int sebelum = model.getRowCount();
        isiForm("TES-5", "Barang Uji", "Elektronik", "5", "abc");
        String gambar = "13-harga-bukan-angka-ditolak.png";
        String p = klikDenganDialog("btnTambah", gambar, true, false);
        String[] varian = {"NaN", "1e3", "15.000"};
        StringBuilder sb = new StringBuilder();
        boolean semua = true;
        for (String v : varian) {
            klik("btnBersihkan");
            isiForm("TES-5", "Barang Uji", "Elektronik", "5", v);
            String pv = klikDenganDialog("btnTambah", null, true, false);
            semua &= pv.contains("angka");
            sb.append("'").append(v).append("' ditolak; ");
        }
        catat("G13", "Harga bukan angka ditolak",
                "Tambah dengan harga 'abc' ditolak; varian 'NaN', '1e3', dan '15.000' (pemisah ribuan) juga ditolak; tidak ada baris baru",
                "'abc': \"" + ringkas(p) + "\"; " + sb + "jumlah baris tetap " + model.getRowCount(),
                p.contains("angka") && semua && model.getRowCount() == sebelum, gambar);
    }

    private static void g14UbahTanpaPilihan() throws Exception {
        klik("btnBersihkan");
        isiForm("", "Nama Diubah", "Perabot", "1", "1");
        int sebelum = model.getRowCount();
        BigDecimal totalSebelum = service.totalNilaiPersediaan();
        boolean tanpaPilihan = tabel.getSelectedRow() == -1;
        String gambar = "14-ubah-tanpa-pilihan.png";
        String p = klikDenganDialog("btnUbah", gambar, true, false);
        catat("G14", "Ubah tanpa baris terpilih",
                "Tanpa memilih baris, tekan Ubah: ditolak dengan pesan 'belum ada baris yang dipilih'; data tidak berubah",
                "Baris terpilih: " + (tanpaPilihan ? "tidak ada" : "ada") + "; pesan: \"" + ringkas(p) + "\"; jumlah baris " + sebelum + " -> " + model.getRowCount()
                        + "; total tetap " + Tampilan.rupiah(service.totalNilaiPersediaan()),
                tanpaPilihan && p.contains("Belum ada baris") && model.getRowCount() == sebelum
                        && service.totalNilaiPersediaan().compareTo(totalSebelum) == 0, gambar);
    }

    private static void g15HapusTanpaPilihan() throws Exception {
        klik("btnBersihkan");
        int sebelum = model.getRowCount();
        boolean tanpaPilihan = tabel.getSelectedRow() == -1;
        String gambar = "15-hapus-tanpa-pilihan.png";
        String p = klikDenganDialog("btnHapus", gambar, true, false);
        boolean bukanKonfirmasi = !"konfirmasi".equals(dialog.jenisTerakhir);
        catat("G15", "Hapus tanpa baris terpilih",
                "Tanpa memilih baris, tekan Hapus: ditolak dengan pesan 'belum ada baris yang dipilih'; tidak ada dialog konfirmasi hapus; data tidak berubah",
                "Baris terpilih: " + (tanpaPilihan ? "tidak ada" : "ada") + "; pesan (jenis " + dialog.jenisTerakhir + "): \"" + ringkas(p)
                        + "\"; jumlah baris " + sebelum + " -> " + model.getRowCount(),
                tanpaPilihan && bukanKonfirmasi && p.contains("Belum ada baris") && model.getRowCount() == sebelum, gambar);
    }

    private static void g16Bersihkan() throws Exception {
        pilihKode("PRB-001");
        boolean terisi = !teks("tfNama").isEmpty();
        klik("btnBersihkan");
        boolean kosong = teks("tfKode").isEmpty() && teks("tfNama").isEmpty() && teksKategori().isEmpty()
                && teks("tfJumlah").isEmpty() && teks("tfHarga").isEmpty();
        boolean tanpaPilihan = tabel.getSelectedRow() == -1;
        boolean kodeBisaDiisi = ((JTextComponent) cari(panel, "tfKode")).isEditable();
        String gambar = "16-bersihkan.png";
        foto(gambar, null, 0);
        catat("G16", "Bersihkan form",
                "Setelah memilih PRB-001 (form terisi), tekan Bersihkan: semua isian kosong, pilihan baris dilepas, kode bisa diisi lagi (mode tambah)",
                "Form terisi sebelumnya: " + terisi + "; sesudah Bersihkan: form kosong " + kosong + ", tanpa pilihan " + tanpaPilihan
                        + ", kode dapat diisi " + kodeBisaDiisi + "; " + teks("lblMode"),
                terisi && kosong && tanpaPilihan && kodeBisaDiisi, gambar);
    }

    private static void g17SelTidakBisaDiedit() throws Exception {
        final boolean[] bisaEdit = new boolean[1];
        final boolean[] modelEdit = new boolean[1];
        edt(() -> {
            bisaEdit[0] = tabel.editCellAt(0, BarangTableModel.KOL_NAMA);
            modelEdit[0] = model.isCellEditable(0, BarangTableModel.KOL_NAMA);
        });
        catat("G17", "Klik dua kali sel tabel",
                "Sel tabel tidak dapat diedit langsung (perubahan hanya lewat form dan tombol)",
                "editCellAt(0, Nama) menghasilkan " + bisaEdit[0] + "; isCellEditable = " + modelEdit[0],
                !bisaEdit[0] && !modelEdit[0], "-");
    }

    // ----------------------------------------------- pengganti dialog untuk uji

    /** Mencatat pesan dan menggambar dialog di atas panel pada saat dialog "muncul". */
    static class DialogUji implements Pemberitahuan {
        int jumlah = 0;
        boolean jawabanHapus = false;
        String jenisTerakhir = "";
        String pesanTerakhir = "";
        BufferedImage gambarTerakhir;
        int dialogBawah;

        @Override
        public void galat(Component induk, String judul, String pesan) {
            rekam("galat", induk, judul, pesan, JOptionPane.ERROR_MESSAGE);
        }

        @Override
        public void peringatan(Component induk, String judul, String pesan) {
            rekam("peringatan", induk, judul, pesan, JOptionPane.WARNING_MESSAGE);
        }

        @Override
        public boolean konfirmasiHapus(Component induk, String pesan) {
            rekam("konfirmasi", induk, "Konfirmasi Hapus", pesan, JOptionPane.WARNING_MESSAGE);
            return jawabanHapus;
        }

        private void rekam(String jenis, Component induk, String judul, String pesan, int tipe) {
            jumlah++;
            jenisTerakhir = jenis;
            pesanTerakhir = pesan;
            String dibungkus = DialogSwing.bungkus(pesan, DialogSwing.LEBAR_BARIS);
            JOptionPane pane;
            if ("konfirmasi".equals(jenis)) {
                Object[] opsi = {TOMBOL_HAPUS, TOMBOL_BATAL};
                pane = new JOptionPane(pesan, tipe, JOptionPane.YES_NO_OPTION, null, opsi, TOMBOL_BATAL);
            } else {
                pane = new JOptionPane(dibungkus, tipe);
            }
            JPanel jendela = new JPanel(new BorderLayout());
            jendela.setBorder(BorderFactory.createLineBorder(new Color(0x4A5E82), 2));
            JLabel judulBar = new JLabel(" " + judul);
            judulBar.setOpaque(true);
            judulBar.setBackground(new Color(0x7A8FB5));
            judulBar.setForeground(Color.WHITE);
            judulBar.setFont(judulBar.getFont().deriveFont(Font.BOLD, 13f));
            judulBar.setPreferredSize(new Dimension(10, 24));
            jendela.add(judulBar, BorderLayout.NORTH);
            jendela.add(pane, BorderLayout.CENTER);
            jendela.setSize(jendela.getPreferredSize());
            tataLetak(jendela);

            JComponent dasar = (JComponent) induk;
            tataLetak(dasar);
            BufferedImage img = lukis(dasar);
            Graphics2D g = img.createGraphics();
            int x = (dasar.getWidth() - jendela.getWidth()) / 2;
            int y = (dasar.getHeight() - jendela.getHeight()) / 2;
            g.setColor(new Color(0, 0, 0, 60));
            g.fillRect(x + 5, y + 5, jendela.getWidth(), jendela.getHeight());   // bayangan
            g.translate(x, y);
            RenderingHints dummy = null;
            jendela.paint(g);
            g.dispose();
            gambarTerakhir = img;
            dialogBawah = y + jendela.getHeight();
        }
    }

    // -------------------------------------------------------------- pembantu

    private interface UjiAksi { void jalankan() throws Exception; }

    private static void catat(String id, String kasus, String diharapkan, String aktual, boolean lulus, String gambar) {
        if (!lulus) {
            gagal++;
        }
        HASIL.add(new String[]{id, kasus, diharapkan, aktual, lulus ? "LULUS" : "GAGAL", gambar});
        System.out.println("[" + (lulus ? "LULUS" : "GAGAL") + "] " + id + " " + kasus);
    }

    private static String ringkas(String s) {
        return s.replace('\n', ' ').replaceAll("\\s+", " ").trim();
    }

    private static void edt(UjiAksi a) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            try {
                a.jalankan();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    private static void isiForm(String kode, String nama, String kategori, String jumlah, String harga) throws Exception {
        edt(() -> {
            ((JTextComponent) cari(panel, "tfKode")).setText(kode);
            setTeksKategori(kategori);
            ((JTextComponent) cari(panel, "tfNama")).setText(nama);
            ((JTextComponent) cari(panel, "tfJumlah")).setText(jumlah);
            ((JTextComponent) cari(panel, "tfHarga")).setText(harga);
        });
    }

    private static void isiFormTanpaKode(String nama, String kategori, String jumlah, String harga) throws Exception {
        edt(() -> {
            setTeksKategori(kategori);
            ((JTextComponent) cari(panel, "tfNama")).setText(nama);
            ((JTextComponent) cari(panel, "tfJumlah")).setText(jumlah);
            ((JTextComponent) cari(panel, "tfHarga")).setText(harga);
        });
    }

    @SuppressWarnings("unchecked")
    private static void setTeksKategori(String teks) {
        JComboBox<String> cb = (JComboBox<String>) cari(panel, "cbKategori");
        ((JTextComponent) cb.getEditor().getEditorComponent()).setText(teks);   // seperti mengetik di kolom kategori
    }

    @SuppressWarnings("unchecked")
    private static String teksKategori() throws Exception {
        final String[] hasil = new String[1];
        edt(() -> {
            JComboBox<String> cb = (JComboBox<String>) cari(panel, "cbKategori");
            Object o = cb.getEditor().getItem();
            hasil[0] = o == null ? "" : o.toString();
        });
        return hasil[0];
    }

    private static String teks(String nama) throws Exception {
        final String[] hasil = new String[1];
        edt(() -> {
            Component c = cari(panel, nama);
            hasil[0] = c instanceof JLabel ? ((JLabel) c).getText() : ((JTextComponent) c).getText();
        });
        return hasil[0];
    }

    private static boolean totalLabelBenar() throws Exception {
        String t = teks("lblTotal");
        return t.contains(Tampilan.rupiah(service.totalNilaiPersediaan())) && t.contains("Jenis barang: " + service.jumlahBarang());
    }

    private static void pilihKode(String kode) throws Exception {
        edt(() -> {
            int m = model.cariBarisModel(kode);
            int v = tabel.convertRowIndexToView(m);
            tabel.setRowSelectionInterval(v, v);
        });
    }

    private static void klik(String namaTombol) throws Exception {
        edt(() -> ((JButton) cari(panel, namaTombol)).doClick(0));
    }

    /** Menekan tombol yang memunculkan dialog; menyimpan gambar saat dialog tampil; mengembalikan teks pesannya. */
    private static String klikDenganDialog(String namaTombol, String fileGambar, boolean potong, boolean setujuHapus) throws Exception {
        int sebelum = dialog.jumlah;
        dialog.jawabanHapus = setujuHapus;
        klik(namaTombol);
        if (dialog.jumlah != sebelum + 1) {
            throw new IllegalStateException("Dialog yang diharapkan tidak muncul untuk tombol " + namaTombol);
        }
        if (fileGambar != null) {
            BufferedImage img = dialog.gambarTerakhir;
            if (potong) {
                img = img.getSubimage(0, 0, img.getWidth(), Math.min(img.getHeight(), dialog.dialogBawah + 14));
            }
            simpan(bungkusJendela(img), fileGambar);
        }
        return dialog.pesanTerakhir;
    }

    private static Component cari(Container root, String nama) {
        for (Component k : root.getComponents()) {
            if (nama.equals(k.getName())) {
                return k;
            }
            if (k instanceof Container) {
                Component r = cari((Container) k, nama);
                if (r != null) {
                    return r;
                }
            }
        }
        return null;
    }

    // ------------------------------------------------- gambar (tanpa layar)

    /** Mengatur ulang tata letak seluruh pohon komponen (panel tidak berada di dalam jendela). */
    static void tataLetak(Component c) {
        if (c instanceof Container) {
            Container k = (Container) c;
            k.doLayout();
            for (Component anak : k.getComponents()) {
                tataLetak(anak);
            }
        }
    }

    static BufferedImage lukis(JComponent c) {
        BufferedImage img = new BufferedImage(c.getWidth(), c.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        c.paint(g);
        g.dispose();
        return img;
    }

    /** Gambar panel (atas 'potongTinggi' piksel bila > 0). Judul jendela ditambahkan pada gambar. */
    private static void foto(String namaFile, BufferedImage lain, int potongTinggi) throws Exception {
        final BufferedImage[] hasil = new BufferedImage[1];
        edt(() -> {
            tataLetak(panel);
            BufferedImage img = lukis(panel);
            if (potongTinggi > 0) {
                img = img.getSubimage(0, 0, img.getWidth(), Math.min(potongTinggi, img.getHeight()));
            }
            hasil[0] = img;
        });
        simpan(bungkusJendela(hasil[0]), namaFile);
    }

    /** Menambahkan bilah judul jendela di atas gambar isi panel. */
    private static BufferedImage bungkusJendela(BufferedImage isi) {
        int bar = 28;
        BufferedImage img = new BufferedImage(isi.getWidth() + 2, isi.getHeight() + bar + 1, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(new Color(0x4A5E82));
        g.fillRect(0, 0, img.getWidth(), img.getHeight());
        g.setColor(new Color(0x7A8FB5));
        g.fillRect(1, 1, img.getWidth() - 2, bar - 1);
        g.setColor(Color.WHITE);
        g.setFont(new JLabel().getFont().deriveFont(Font.BOLD, 13f));
        g.drawString(InventarisFrame.JUDUL, 10, 19);
        g.drawImage(isi, 1, bar, null);
        g.dispose();
        return img;
    }

    private static void simpan(BufferedImage img, String namaFile) throws IOException {
        ImageIO.write(img, "png", GAMBAR.resolve(namaFile).toFile());
    }

    private static void tulisHasil() throws IOException {
        List<String> tsv = new ArrayList<>();
        List<String> txt = new ArrayList<>();
        tsv.add("id\tkasus\tdiharapkan\taktual\tstatus\tgambar");
        for (String[] r : HASIL) {
            tsv.add(String.join("\t", r).replace("\n", " "));
            txt.add("[" + r[4] + "] " + r[0] + " - " + r[1]);
            txt.add("    Diharapkan : " + r[2]);
            txt.add("    Aktual     : " + r[3]);
            txt.add("    Bukti      : " + r[5]);
        }
        txt.add("");
        txt.add("RINGKASAN: " + (HASIL.size() - gagal) + " dari " + HASIL.size() + " skenario antarmuka lulus.");
        Files.write(FOLDER.resolve("hasil-uji-gui.tsv"), tsv, StandardCharsets.UTF_8);
        Files.write(FOLDER.resolve("hasil-uji-gui.txt"), txt, StandardCharsets.UTF_8);
    }
}
