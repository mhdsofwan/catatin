package view;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 *
 * @author Sofwan
 */

/**
 * Model tabel generik: satu kelas untuk semua tabel. Isi tiap kolom diambil dari objek lewat
 * fungsi (lambda) yang diberikan, jadi tidak perlu satu kelas model per entitas.
 *
 * @param <T> tipe objek pada setiap baris
 */
public class TabelModel<T> extends AbstractTableModel {

    private final String[] kolom;
    private final List<Function<T, Object>> pengambil;
    private List<T> data = new ArrayList<>();

    public TabelModel(String[] kolom, List<Function<T, Object>> pengambil) {
        if (kolom.length != pengambil.size()) {
            throw new IllegalArgumentException("Jumlah judul kolom dan pengambil nilai harus sama.");
        }
        this.kolom = kolom;
        this.pengambil = pengambil;
    }

    public void setData(List<T> baru) {
        data = new ArrayList<>(baru);
        fireTableDataChanged();
    }

    public T getBaris(int indeks) {
        return data.get(indeks);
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
    public String getColumnName(int indeks) {
        return kolom[indeks];
    }

    @Override
    public Object getValueAt(int baris, int kolomKe) {
        return pengambil.get(kolomKe).apply(data.get(baris));
    }
}
