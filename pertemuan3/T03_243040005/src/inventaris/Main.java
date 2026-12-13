package inventaris;

import inventaris.dao.BarangDaoMemori;
import inventaris.service.BarangService;
import inventaris.ui.InventarisFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Titik masuk aplikasi Inventaris Barang (Tugas 3). */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // Tetap memakai tampilan bawaan Swing.
            }
            BarangService service = new BarangService(new BarangDaoMemori());
            DataContoh.muat(service);
            new InventarisFrame(service).setVisible(true);
        });
    }
}
