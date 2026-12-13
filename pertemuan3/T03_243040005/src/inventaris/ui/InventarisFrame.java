package inventaris.ui;

import inventaris.service.BarangService;
import java.awt.Dimension;
import javax.swing.JFrame;

/** Jendela aplikasi: membungkus InventarisPanel dengan dialog Swing sungguhan. */
public class InventarisFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    public static final String JUDUL =
            "Inventaris Barang - Mochammad Ibnu Elang Dirgantara (243040005)";

    public InventarisFrame(BarangService service) {
        super(JUDUL);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setContentPane(new InventarisPanel(service, new DialogSwing()));
        pack();
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
    }
}
