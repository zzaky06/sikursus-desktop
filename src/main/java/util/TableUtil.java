package util;

import java.util.Comparator;
import java.util.regex.Pattern;
import javax.swing.JTable;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;

public class TableUtil {

    private static final Pattern ANGKA = Pattern.compile("^(Rp\\.?\\s*)?-?[\\d.,]+$");

    /** Aktifkan sort klik header kolom. Angka diurutkan sebagai angka, selain itu sebagai teks. */
    public static void enableSorting(JTable table) {
        TableRowSorter<TableModel> sorter = new TableRowSorter<>(table.getModel());

        Comparator<Object> pintar = (a, b) -> {
            if (a == null && b == null) return 0;
            if (a == null) return -1;
            if (b == null) return 1;
            if (a instanceof Number && b instanceof Number) {
                return Double.compare(((Number) a).doubleValue(), ((Number) b).doubleValue());
            }
            String sa = a.toString().trim();
            String sb = b.toString().trim();
            if (ANGKA.matcher(sa).matches() && ANGKA.matcher(sb).matches()) {
                try {
                    return Double.compare(keAngka(sa), keAngka(sb));
                } catch (NumberFormatException ignored) {
                    // jatuh ke perbandingan teks
                }
            }
            return sa.compareToIgnoreCase(sb);
        };

        for (int i = 0; i < table.getModel().getColumnCount(); i++) {
            sorter.setComparator(i, pintar);
        }
        table.setRowSorter(sorter);
    }

    private static double keAngka(String s) {
        String t = s.replaceAll("(?i)rp\\.?", "").replaceAll("\\s", "");
        if (t.contains(",") || t.indexOf('.') != t.lastIndexOf('.')) {
            t = t.replace(".", "").replace(",", ".");   // format Indonesia: 1.500.000,50
        }
        return Double.parseDouble(t);
    }
}