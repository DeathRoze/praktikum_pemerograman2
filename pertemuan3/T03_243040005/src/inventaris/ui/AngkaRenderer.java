package inventaris.ui;

import java.math.BigDecimal;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

/** Renderer sel angka: rata kanan dan berformat, tanpa mengubah tipe nilai di model. */
public class AngkaRenderer extends DefaultTableCellRenderer {
    private static final long serialVersionUID = 1L;

    public AngkaRenderer() {
        setHorizontalAlignment(SwingConstants.RIGHT);
    }

    @Override
    protected void setValue(Object nilai) {
        if (nilai instanceof BigDecimal) {
            setText(Tampilan.rupiah((BigDecimal) nilai));
        } else if (nilai instanceof Number) {
            setText(Tampilan.angka(((Number) nilai).longValue()));
        } else {
            super.setValue(nilai);
        }
    }
}
