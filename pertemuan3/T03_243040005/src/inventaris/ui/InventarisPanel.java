package inventaris.ui;

import inventaris.model.Barang;
import inventaris.service.BarangService;
import inventaris.service.Masukan;
import inventaris.service.ValidasiException;
import inventaris.service.ValidasiException.Bidang;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.Border;
import javax.swing.table.TableColumnModel;
import javax.swing.text.JTextComponent;

/**
 * Panel utama Inventaris Barang: form input, tombol aksi, dan JTable.
 * Dipasang di InventarisFrame; dipisah dari jendela agar dapat diuji tanpa layar.
 *
 * Alur: GUI membaca teks form -> Masukan (validasi/konversi) -> BarangService
 * (aturan unik/ada) -> DAO (koleksi di memori) -> GUI memuat ulang
 * BarangTableModel -> JTable menampilkan.
 */
public class InventarisPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private enum Jenis { INFO, SUKSES, GALAT }

    private static final Color MERAH = new Color(0xC6, 0x28, 0x28);
    private static final Color HIJAU = new Color(0x2E, 0x7D, 0x32);
    private static final Color ABU = new Color(0x55, 0x55, 0x55);

    private final BarangService service;
    private final Pemberitahuan pemberitahuan;
    private final BarangTableModel model = new BarangTableModel();
    private final JTable tabel = new JTable(model);

    private final JTextField tfKode = new JTextField(12);
    private final JTextField tfNama = new JTextField(26);
    private final JComboBox<String> cbKategori = new JComboBox<>();
    private final JTextField tfJumlah = new JTextField(8);
    private final JTextField tfHarga = new JTextField(12);

    private final JButton btnTambah = new JButton("Tambah");
    private final JButton btnUbah = new JButton("Ubah");
    private final JButton btnHapus = new JButton("Hapus");
    private final JButton btnBersihkan = new JButton("Bersihkan");

    private final JLabel lblMode = new JLabel();
    private final JLabel lblStatus = new JLabel(" ");
    private final JLabel lblTotal = new JLabel(" ");

    private final Map<JComponent, Border> borderAsli = new HashMap<>();

    public InventarisPanel(BarangService service, Pemberitahuan pemberitahuan) {
        this.service = service;
        this.pemberitahuan = pemberitahuan;

        namaiKomponen();
        siapkanTabel();
        siapkanTataLetak();
        pasangListener();

        muatUlang();
        setModeTambah();
        setStatus("Siap. " + model.getRowCount() + " barang ditampilkan dari memori. "
                + "Data tidak disimpan permanen dan hilang saat aplikasi ditutup.", Jenis.INFO);
    }

    // ------------------------------------------------------------------ setup

    private void namaiKomponen() {
        tabel.setName("tabelBarang");
        tfKode.setName("tfKode");
        tfNama.setName("tfNama");
        cbKategori.setName("cbKategori");
        tfJumlah.setName("tfJumlah");
        tfHarga.setName("tfHarga");
        btnTambah.setName("btnTambah");
        btnUbah.setName("btnUbah");
        btnHapus.setName("btnHapus");
        btnBersihkan.setName("btnBersihkan");
        lblMode.setName("lblMode");
        lblStatus.setName("lblStatus");
        lblTotal.setName("lblTotal");
    }

    private void siapkanTabel() {
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setAutoCreateRowSorter(true); // sorting lewat klik header kolom
        tabel.setFillsViewportHeight(true);
        tabel.setRowHeight(24);
        tabel.setDefaultRenderer(Integer.class, new AngkaRenderer());
        tabel.setDefaultRenderer(BigDecimal.class, new AngkaRenderer());

        TableColumnModel kolom = tabel.getColumnModel();
        int[] lebar = {90, 270, 120, 80, 130, 160};
        for (int i = 0; i < lebar.length; i++) {
            kolom.getColumn(i).setPreferredWidth(lebar[i]);
        }

        cbKategori.setEditable(true);
    }

    private void siapkanTataLetak() {
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        add(buatPanelForm(), BorderLayout.NORTH);

        JScrollPane gulir = new JScrollPane(tabel);
        gulir.setColumnHeaderView(tabel.getTableHeader()); // header kolom tampil walau panel belum dipasang di jendela
        gulir.setPreferredSize(new Dimension(940, 380));
        add(gulir, BorderLayout.CENTER);

        JPanel status = new JPanel(new BorderLayout(12, 0));
        status.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY));
        lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD));
        status.add(lblStatus, BorderLayout.CENTER);
        status.add(lblTotal, BorderLayout.EAST);
        add(status, BorderLayout.SOUTH);
    }

    private JPanel buatPanelForm() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createTitledBorder("Form Barang"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 6, 4, 6);
        c.anchor = GridBagConstraints.WEST;

        tambahLabel(p, c, 0, 0, "Kode *");
        tambahField(p, c, 1, 0, tfKode, 0.3);
        tambahLabel(p, c, 2, 0, "Nama Barang *");
        tambahField(p, c, 3, 0, tfNama, 0.7);

        tambahLabel(p, c, 0, 1, "Kategori *");
        tambahField(p, c, 1, 1, cbKategori, 0.3);
        tambahLabel(p, c, 2, 1, "Jumlah *");
        tambahField(p, c, 3, 1, tfJumlah, 0.7);

        tambahLabel(p, c, 0, 2, "Harga (Rp) *");
        tambahField(p, c, 1, 2, tfHarga, 0.3);
        lblMode.setFont(lblMode.getFont().deriveFont(Font.BOLD));
        c.gridx = 2;
        c.gridy = 2;
        c.gridwidth = 2;
        c.weightx = 0.7;
        c.fill = GridBagConstraints.HORIZONTAL;
        p.add(lblMode, c);

        JLabel petunjuk = new JLabel("<html>Kode: huruf/angka/titik/minus/garis bawah, maks. 20 karakter, harus unik. "
                + "Jumlah: bilangan bulat &gt;= 0. Harga: angka &gt;= 0, contoh 15000 atau 15000.50.</html>");
        petunjuk.setForeground(ABU);
        petunjuk.setFont(petunjuk.getFont().deriveFont(Font.PLAIN, 11f));
        c.gridx = 0;
        c.gridy = 3;
        c.gridwidth = 4;
        c.weightx = 1;
        p.add(petunjuk, c);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnTambah.setMnemonic('T');
        btnUbah.setMnemonic('U');
        btnHapus.setMnemonic('H');
        btnBersihkan.setMnemonic('B');
        tombol.add(btnTambah);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnBersihkan);
        c.gridy = 4;
        c.insets = new Insets(6, 2, 6, 6);
        p.add(tombol, c);
        return p;
    }

    private void tambahLabel(JPanel p, GridBagConstraints c, int x, int y, String teks) {
        c.gridx = x;
        c.gridy = y;
        c.gridwidth = 1;
        c.weightx = 0;
        c.fill = GridBagConstraints.NONE;
        p.add(new JLabel(teks), c);
    }

    private void tambahField(JPanel p, GridBagConstraints c, int x, int y, JComponent f, double bobot) {
        c.gridx = x;
        c.gridy = y;
        c.gridwidth = 1;
        c.weightx = bobot;
        c.fill = GridBagConstraints.HORIZONTAL;
        p.add(f, c);
    }

    private void pasangListener() {
        btnTambah.addActionListener(e -> aksiTambah());
        btnUbah.addActionListener(e -> aksiUbah());
        btnHapus.addActionListener(e -> aksiHapus());
        btnBersihkan.addActionListener(e -> aksiBersihkan());

        // Memilih baris -> isi form. Kode terkunci agar identitas barang tidak berubah.
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            Barang b = barangTerpilih();
            if (b == null) {
                setModeTambah();
            } else {
                isiForm(b);
            }
        });
    }

    // ----------------------------------------------------------------- aksi

    private void aksiTambah() {
        resetTanda();
        try {
            Barang baru = Masukan.bacaBarang(tfKode.getText(), tfNama.getText(),
                    teksKategori(), tfJumlah.getText(), tfHarga.getText());
            service.tambah(baru);
            muatUlang();
            bersihkanForm();
            gulirKe(baru.getKode());
            setStatus("Barang " + baru.getKode() + " ditambahkan ke daftar di memori. "
                    + "Nilai persediaan: " + Tampilan.rupiah(baru.getNilaiPersediaan()) + ".", Jenis.SUKSES);
        } catch (ValidasiException ex) {
            tampilkanGalat(ex);
        } catch (IllegalArgumentException ex) {
            tampilkanGalat(new ValidasiException(Bidang.PILIHAN, ex.getMessage()));
        }
    }

    private void aksiUbah() {
        Barang lama = barangTerpilih();
        if (lama == null) {
            peringatanTanpaPilihan("Ubah");
            return;
        }
        resetTanda();
        try {
            // Kode diambil dari baris terpilih (identitas), bukan dari teks form.
            Barang baru = Masukan.bacaBarang(lama.getKode(), tfNama.getText(),
                    teksKategori(), tfJumlah.getText(), tfHarga.getText());
            service.ubah(baru);
            muatUlang();
            pilihBaris(baru.getKode());
            setStatus("Barang " + baru.getKode() + " diperbarui. Nilai persediaan: "
                    + Tampilan.rupiah(lama.getNilaiPersediaan()) + " menjadi "
                    + Tampilan.rupiah(baru.getNilaiPersediaan()) + ".", Jenis.SUKSES);
        } catch (ValidasiException ex) {
            tampilkanGalat(ex);
        } catch (IllegalArgumentException ex) {
            tampilkanGalat(new ValidasiException(Bidang.PILIHAN, ex.getMessage()));
        }
    }

    private void aksiHapus() {
        Barang b = barangTerpilih();
        if (b == null) {
            peringatanTanpaPilihan("Hapus");
            return;
        }
        resetTanda();
        boolean setuju = pemberitahuan.konfirmasiHapus(this,
                "Hapus barang berikut dari daftar?\n\n"
                + "Kode: " + b.getKode() + "\n"
                + "Nama: " + b.getNama() + "\n"
                + "Nilai persediaan: " + Tampilan.rupiah(b.getNilaiPersediaan()) + "\n\n"
                + "Tindakan ini tidak dapat dibatalkan.");
        if (!setuju) { // memilih Batal atau menutup dialog
            setStatus("Penghapusan dibatalkan. Data tidak berubah.", Jenis.INFO);
            return;
        }
        try {
            service.hapus(b.getKode());
            muatUlang();
            bersihkanForm();
            setStatus("Barang " + b.getKode() + " dihapus dari daftar di memori.", Jenis.SUKSES);
        } catch (ValidasiException ex) {
            muatUlang();
            tampilkanGalat(ex);
        }
    }

    private void aksiBersihkan() {
        resetTanda();
        bersihkanForm();
        setStatus("Form dikosongkan. Siap menambah barang baru.", Jenis.INFO);
    }

    // ------------------------------------------------------------ bantuan GUI

    /** Barang pada baris terpilih (indeks view dikonversi ke indeks model), atau null. */
    private Barang barangTerpilih() {
        int barisView = tabel.getSelectedRow();
        if (barisView < 0) {
            return null;
        }
        int barisModel = tabel.convertRowIndexToModel(barisView);
        return model.getBarang(barisModel);
    }

    private void muatUlang() {
        String teksKategoriSaatIni = teksKategori();
        model.setData(service.daftar());
        cbKategori.removeAllItems();
        for (String k : service.daftarKategori()) {
            cbKategori.addItem(k);
        }
        cbKategori.setSelectedItem(teksKategoriSaatIni);
        lblTotal.setText("Jenis barang: " + service.jumlahBarang()
                + "   |   Total nilai persediaan: " + Tampilan.rupiah(service.totalNilaiPersediaan()));
    }

    private void isiForm(Barang b) {
        resetTanda();
        tfKode.setText(b.getKode());
        tfNama.setText(b.getNama());
        cbKategori.setSelectedItem(b.getKategori());
        tfJumlah.setText(String.valueOf(b.getJumlah()));
        tfHarga.setText(b.getHarga().stripTrailingZeros().toPlainString());
        tfKode.setEditable(false);
        lblMode.setText("Mode: mengubah barang " + b.getKode() + " (kode terkunci; tekan Bersihkan untuk barang baru)");
    }

    private void bersihkanForm() {
        tabel.clearSelection();
        tfKode.setText("");
        tfNama.setText("");
        cbKategori.setSelectedItem("");
        tfJumlah.setText("");
        tfHarga.setText("");
        setModeTambah();
        tfKode.requestFocusInWindow();
    }

    private void setModeTambah() {
        tfKode.setEditable(true);
        lblMode.setText("Mode: tambah barang baru");
    }

    private String teksKategori() {
        Object o = cbKategori.getEditor().getItem();
        String t = o == null ? "" : o.toString().trim();
        // Samakan ejaan dengan kategori yang sudah ada (mis. "elektronik" -> "Elektronik").
        for (int i = 0; i < cbKategori.getItemCount(); i++) {
            String k = cbKategori.getItemAt(i);
            if (k.equalsIgnoreCase(t)) {
                return k;
            }
        }
        return t;
    }

    private void pilihBaris(String kode) {
        int barisModel = model.cariBarisModel(kode);
        if (barisModel < 0) {
            return;
        }
        int barisView = tabel.convertRowIndexToView(barisModel); // -1 jika tersaring
        if (barisView >= 0) {
            tabel.setRowSelectionInterval(barisView, barisView);
            tabel.scrollRectToVisible(tabel.getCellRect(barisView, 0, true));
        }
    }

    private void gulirKe(String kode) {
        int barisModel = model.cariBarisModel(kode);
        if (barisModel < 0) {
            return;
        }
        int barisView = tabel.convertRowIndexToView(barisModel);
        if (barisView >= 0) {
            tabel.scrollRectToVisible(tabel.getCellRect(barisView, 0, true));
        }
    }

    private void peringatanTanpaPilihan(String aksi) {
        setStatus("Tombol " + aksi + " tidak diproses: belum ada baris yang dipilih.", Jenis.GALAT);
        pemberitahuan.peringatan(this, "Pilih Barang Dahulu",
                "Belum ada baris yang dipilih.\nPilih satu barang di tabel terlebih dahulu, lalu tekan "
                + aksi + ".");
    }

    private void tampilkanGalat(ValidasiException ex) {
        JComponent sasaran = komponenUntuk(ex.getBidang());
        if (sasaran != null) {
            tandaiSalah(sasaran);
        }
        setStatus("Ditolak: " + ex.getMessage().replace('\n', ' '), Jenis.GALAT);
        pemberitahuan.galat(this, "Masukan Tidak Valid", ex.getMessage());
        if (sasaran != null) {
            fokus(sasaran);
        }
    }

    private JComponent komponenUntuk(Bidang bidang) {
        switch (bidang) {
            case KODE: return tfKode;
            case NAMA: return tfNama;
            case KATEGORI: return cbKategori;
            case JUMLAH: return tfJumlah;
            case HARGA: return tfHarga;
            default: return null;
        }
    }

    private void fokus(JComponent c) {
        if (c == cbKategori) {
            cbKategori.getEditor().getEditorComponent().requestFocusInWindow();
        } else {
            c.requestFocusInWindow();
            if (c instanceof JTextComponent) {
                ((JTextComponent) c).selectAll();
            }
        }
    }

    private void tandaiSalah(JComponent c) {
        if (!borderAsli.containsKey(c)) {
            borderAsli.put(c, c.getBorder());
        }
        c.setBorder(BorderFactory.createLineBorder(MERAH, 2));
    }

    private void resetTanda() {
        for (Map.Entry<JComponent, Border> e : borderAsli.entrySet()) {
            e.getKey().setBorder(e.getValue());
        }
        borderAsli.clear();
    }

    private void setStatus(String teks, Jenis jenis) {
        lblStatus.setText(teks);
        switch (jenis) {
            case SUKSES: lblStatus.setForeground(HIJAU); break;
            case GALAT: lblStatus.setForeground(MERAH); break;
            default: lblStatus.setForeground(ABU); break;
        }
    }
}
