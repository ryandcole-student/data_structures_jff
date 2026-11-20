import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * In-memory representation of a parsed CSV file.
 *
 * Row 0 is the header row.  All public "row" parameters are 1-based and count
 * only the data rows (row 1 = first row after the header).
 * All public "header"/column parameters are 1-based and count from the left.
 * Values are returned exactly as they appear in the file (unquoted, but
 * otherwise untrimmed).
 */
public class CSVFile {

    /** rows.get(0) = header, rows.get(1..) = data rows. */
    private final List<List<String>> rows;

    /** Package-private: instances are created by {@link CSVReader}. */
    CSVFile(List<List<String>> rows) {
        List<List<String>> copy = new ArrayList<>(rows.size());
        for (List<String> r : rows) {
            copy.add(Collections.unmodifiableList(new ArrayList<>(r)));
        }
        this.rows = Collections.unmodifiableList(copy);
    }

    /* ------------------------------------------------------------------ */
    /* Header access                                                       */
    /* ------------------------------------------------------------------ */

    /**
     * Returns the trimmed name of the n-th column header (1-based).
     *
     * @throws IndexOutOfBoundsException if n is out of range
     */
    public String getHeader(int n) {
        checkColumn(n);
        return rows.get(0).get(n - 1).trim();
    }

    /** Number of columns. */
    public int getColumnCount() {
        return rows.get(0).size();
    }

    /** Number of data rows (the header row is not counted). */
    public int getRowCount() {
        return rows.size() - 1;
    }

    /* ------------------------------------------------------------------ */
    /* Value access                                                        */
    /* ------------------------------------------------------------------ */

    /**
     * Returns the exact string stored in the given column (1-based) of the
     * given data row (1-based).
     *
     * @throws IndexOutOfBoundsException if header or row is out of range
     */
    public String getValue(int header, int row) {
        checkColumn(header);
        checkRow(row);
        return rows.get(row).get(header - 1);
    }

    /**
     * Same as {@link #getValue(int, int)} but the column is identified by its
     * header name (compared after trimming).
     *
     * @throws IllegalArgumentException  if no column has that header name
     * @throws IndexOutOfBoundsException if row is out of range
     */
    public String getValue(String header, int row) {
        checkRow(row);
        return getValue(indexOfHeader(header), row);
    }

    /* ------------------------------------------------------------------ */
    /* Helpers                                                             */
    /* ------------------------------------------------------------------ */

    private int indexOfHeader(String header) {
        if (header == null) {
            throw new IllegalArgumentException("Header name must not be null");
        }
        String target = header.trim();
        for (int c = 1; c <= getColumnCount(); c++) {
            if (getHeader(c).equals(target)) {
                return c;
            }
        }
        throw new IllegalArgumentException("No column with header \"" + header + "\"");
    }

    private void checkColumn(int n) {
        if (n < 1 || n > getColumnCount()) {
            throw new IndexOutOfBoundsException(
                    "Column " + n + " out of range 1.." + getColumnCount());
        }
    }

    private void checkRow(int row) {
        if (row < 1 || row > getRowCount()) {
            throw new IndexOutOfBoundsException(
                    "Row " + row + " out of range 1.." + getRowCount());
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (List<String> r : rows) {
            sb.append(r).append(System.lineSeparator());
        }
        return sb.toString();
    }
}