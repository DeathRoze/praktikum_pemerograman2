package inventaris.ui;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Format tampilan angka (titik pemisah ribuan, koma desimal). Hanya untuk
 * tampilan: nilai di model tetap Integer/BigDecimal agar sorting numerik.
 */
public final class Tampilan {

    private Tampilan() { }

    private static DecimalFormatSymbols simbol() {
        DecimalFormatSymbols s = new DecimalFormatSymbols(Locale.ROOT);
        s.setGroupingSeparator('.');
        s.setDecimalSeparator(',');
        return s;
    }

    /** Contoh: 1250 menjadi "1.250". */
    public static String angka(long nilai) {
        return new DecimalFormat("#,##0", simbol()).format(nilai);
    }

    /** Contoh: 185000.00 menjadi "Rp 185.000"; 99500.50 menjadi "Rp 99.500,50". */
    public static String rupiah(BigDecimal nilai) {
        boolean berpecahan = nilai.stripTrailingZeros().scale() > 0;
        DecimalFormat f = new DecimalFormat(berpecahan ? "#,##0.00" : "#,##0", simbol());
        return "Rp " + f.format(nilai);
    }
}
