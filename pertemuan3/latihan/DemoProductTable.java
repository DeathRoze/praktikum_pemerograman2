package pertemuan3.latihan;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class DemoProductTable {

    static class ProductTableModel extends AbstractTableModel {
        private final String[] kolom = {"Kode", "Judul", "Jumlah"};
        private final List<Product> data = new ArrayList<>();

        public void setData(List<Product> sumber) {
            data.clear();
            if (sumber != null) {
                data.addAll(sumber);
            }
            fireTableDataChanged();
        }

        public Product getProduct(int barisModel) {
            checkRowIndex(barisModel);
            return data.get(barisModel);
        }

        @Override
        public int getRowCount() {
            return data.size();
        }

        @Override
        public int getColumnCount() {
            return kolom.length;
        }

        @Override
        public String getColumnName(int kolomModel) {
            checkColumnIndex(kolomModel);
            return kolom[kolomModel];
        }

        @Override
        public Class<?> getColumnClass(int kolomModel) {
            checkColumnIndex(kolomModel);
            switch (kolomModel) {
                case 0: return Long.class;
                case 1: return String.class;
                case 2: return Integer.class;
                default: throw new IndexOutOfBoundsException();
            }
        }

        @Override
        public Object getValueAt(int barisModel, int kolomModel) {
            checkRowIndex(barisModel);
            checkColumnIndex(kolomModel);
            Product p = data.get(barisModel);
            switch (kolomModel) {
                case 0: return p.getKode();
                case 1: return p.getJudul();
                case 2: return p.getJumlah();
                default: throw new IndexOutOfBoundsException();
            }
        }

        @Override
        public boolean isCellEditable(int barisModel, int kolomModel) {
            return false; // Sesuai modul: readonly
        }

        private void checkRowIndex(int barisModel) {
            if (barisModel < 0 || barisModel >= data.size()) {
                throw new IndexOutOfBoundsException("Baris model tidak valid: " + barisModel);
            }
        }

        private void checkColumnIndex(int kolomModel) {
            if (kolomModel < 0 || kolomModel >= kolom.length) {
                throw new IndexOutOfBoundsException("Kolom model tidak valid: " + kolomModel);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // 2. Siapkan Data
            List<Product> daftarProduk = new ArrayList<>();
            daftarProduk.add(new Product(1L, "Buku Tulis", 20));
            daftarProduk.add(new Product(2L, "Pensil", 5));
            daftarProduk.add(new Product(3L, "Penghapus", 12));
            daftarProduk.add(new Product(4L, "Spidol", 100));

            ProductTableModel model = new ProductTableModel();
            model.setData(daftarProduk);

            JTable tabel = new JTable(model);
            tabel.setAutoCreateRowSorter(true);

            JFrame frame = new JFrame("Latihan Table");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            frame.add(new JScrollPane(tabel));

            frame.setSize(500, 300);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
