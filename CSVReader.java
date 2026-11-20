import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads and validates CSV files.
 *
 * Supported (RFC 4180 style) syntax:
 *   - fields separated by ','
 *   - fields may be wrapped in double quotes:  "a,b"
 *   - inside a quoted field a literal double quote is written as ""
 *   - quoted fields may contain commas, CR, LF and therefore span several lines
 *   - line terminators:  \n, \r\n or \r
 *   - every row must contain exactly as many fields as the header row
 */
public final class CSVReader {

    private CSVReader() { }

    /* =====================================================================
       PUBLIC API
       ===================================================================== */

    /**
     * Checks the syntax of the CSV file.
     *
     * @return true  -> the file is syntactically valid
     *         false -> invalid; the offending line number, the reason and
     *                  the text of that line are printed to System.out
     */
    public static boolean validate(String fileName) {
        String text;
        try {
            text = readFile(fileName);
        } catch (IOException e) {
            System.out.println("Cannot read file '" + fileName + "': " + e.getMessage());
            return false;
        }
        return validateText(text);
    }

    /** Same as {@link #validate(String)} but reads from any Reader. */
    public static boolean validate(Reader reader) {
        String text;
        try {
            text = readAll(reader);
        } catch (IOException e) {
            System.out.println("Cannot read input: " + e.getMessage());
            return false;
        }
        return validateText(text);
    }

    /**
     * Parses the CSV file and returns it as a {@link CSVFile}.
     *
     * @throws IllegalArgumentException if the file is not valid CSV
     * @throws UncheckedIOException     if the file cannot be read
     */
    public static CSVFile read(String fileName) {
        String text;
        try {
            text = readFile(fileName);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read file '" + fileName + "'", e);
        }
        return toCSVFile(text, fileName);
    }

    /** Same as {@link #read(String)} but reads from any Reader. */
    public static CSVFile read(Reader reader) {
        String text;
        try {
            text = readAll(reader);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read CSV input", e);
        }
        return toCSVFile(text, "<reader>");
    }

    /* =====================================================================
       INTERNALS
       ===================================================================== */

    private static CSVFile toCSVFile(String text, String source) {
        ParseResult res = parse(text);
        if (!res.valid) {
            throw new IllegalArgumentException(
                    "Invalid CSV (" + source + ") at line " + res.errorLine
                            + ": " + res.errorMessage);
        }
        return new CSVFile(res.rows);
    }

    private static boolean validateText(String text) {
        ParseResult res = parse(text);
        if (res.valid) {
            return true;
        }
        System.out.println("CSV syntax error at line " + res.errorLine
                + ": " + res.errorMessage);
        String bad = extractLine(text, res.errorLine);
        if (bad != null) {
            System.out.println(">>> " + bad);
        }
        return false;
    }

    /** Result of a parse run: either the rows or a single error. */
    private static final class ParseResult {
        final List<List<String>> rows = new ArrayList<>();
        boolean valid = true;
        int errorLine = -1;
        String errorMessage;

        void error(int line, String message) {
            this.valid = false;
            this.errorLine = line;
            this.errorMessage = message;
        }
    }

    private static ParseResult parse(String raw) {
        ParseResult res = new ParseResult();

        final int start = (!raw.isEmpty() && raw.charAt(0) == '\uFEFF') ? 1 : 0; // BOM
        final int n = raw.length();

        final int FIELD_START = 0, UNQUOTED = 1, QUOTED = 2, AFTER_QUOTE = 3;

        List<List<String>> rows = res.rows;
        List<Integer> startLines = new ArrayList<>();
        List<String> row = new ArrayList<>();
        StringBuilder field = new StringBuilder();

        int state = FIELD_START;
        int line = 1;
        int rowStartLine = 1;
        int quoteStartLine = 1;
        int i = start;

        while (i < n) {
            char ch = raw.charAt(i);

            switch (state) {

            case FIELD_START:
                if (ch == '"') {
                    quoteStartLine = line;
                    state = QUOTED;
                    i++;
                } else if (ch == ',') {
                    row.add("");
                    i++;
                } else if (ch == '\r' || ch == '\n') {
                    i = skipNewline(raw, i);
                    row.add("");
                    rows.add(row);
                    startLines.add(rowStartLine);
                    row = new ArrayList<>();
                    rowStartLine = ++line;
                } else {
                    field.append(ch);
                    state = UNQUOTED;
                    i++;
                }
                break;

            case UNQUOTED:
                if (ch == ',') {
                    row.add(field.toString());
                    field.setLength(0);
                    state = FIELD_START;
                    i++;
                } else if (ch == '\r' || ch == '\n') {
                    i = skipNewline(raw, i);
                    row.add(field.toString());
                    field.setLength(0);
                    rows.add(row);
                    startLines.add(rowStartLine);
                    row = new ArrayList<>();
                    rowStartLine = ++line;
                    state = FIELD_START;
                } else if (ch == '"') {
                    res.error(line, "Unexpected '\"' inside an unquoted field");
                    return res;
                } else {
                    field.append(ch);
                    i++;
                }
                break;

            case QUOTED:
                if (ch == '"') {
                    state = AFTER_QUOTE;
                    i++;
                } else {
                    if (ch == '\n') {
                        line++;
                    } else if (ch == '\r' && (i + 1 >= n || raw.charAt(i + 1) != '\n')) {
                        line++;
                    }
                    field.append(ch);
                    i++;
                }
                break;

            case AFTER_QUOTE:
                if (ch == '"') {                 // escaped quote  ""
                    field.append('"');
                    state = QUOTED;
                    i++;
                } else if (ch == ',') {
                    row.add(field.toString());
                    field.setLength(0);
                    state = FIELD_START;
                    i++;
                } else if (ch == '\r' || ch == '\n') {
                    i = skipNewline(raw, i);
                    row.add(field.toString());
                    field.setLength(0);
                    rows.add(row);
                    startLines.add(rowStartLine);
                    row = new ArrayList<>();
                    rowStartLine = ++line;
                    state = FIELD_START;
                } else {
                    res.error(line, "Unexpected character '" + ch
                            + "' after the closing '\"' of a quoted field");
                    return res;
                }
                break;

            default:
                throw new AssertionError();
            }
        }

        /* ---- end of input ---- */
        if (state == QUOTED) {
            res.error(quoteStartLine, "Unterminated quoted field (missing closing '\"')");
            return res;
        }

        if (state == FIELD_START) {
            // only flush a row if there is something pending (not a trailing newline)
            if (!row.isEmpty()) {
                row.add("");
                rows.add(row);
                startLines.add(rowStartLine);
            }
        } else { // UNQUOTED or AFTER_QUOTE
            row.add(field.toString());
            rows.add(row);
            startLines.add(rowStartLine);
        }

        /* ---- structural checks ---- */
        if (rows.isEmpty()) {
            res.error(1, "File is empty (no header row)");
            return res;
        }

        int expected = rows.get(0).size();
        for (int r = 1; r < rows.size(); r++) {
            int actual = rows.get(r).size();
            if (actual != expected) {
                res.error(startLines.get(r),
                        "Expected " + expected + " field(s) but found " + actual);
                return res;
            }
        }
        return res;
    }

    private static int skipNewline(String text, int i) {
        if (text.charAt(i) == '\r'
                && i + 1 < text.length()
                && text.charAt(i + 1) == '\n') {
            return i + 2;
        }
        return i + 1;
    }

    /** Returns the raw text of the given 1-based line (without terminator). */
    private static String extractLine(String text, int lineNo) {
        int current = 1;
        int from = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\n' || c == '\r') {
                if (current == lineNo) {
                    return text.substring(from, i);
                }
                if (c == '\r' && i + 1 < text.length() && text.charAt(i + 1) == '\n') {
                    i++;
                }
                current++;
                from = i + 1;
            }
        }
        return current == lineNo ? text.substring(from) : null;
    }

    private static String readFile(String fileName) throws IOException {
        byte[] bytes = Files.readAllBytes(Paths.get(fileName));
        return new String(bytes, StandardCharsets.UTF_8);
    }

    private static String readAll(Reader reader) throws IOException {
        StringBuilder sb = new StringBuilder();
        char[] buffer = new char[8192];
        int read;
        while ((read = reader.read(buffer)) != -1) {
            sb.append(buffer, 0, read);
        }
        return sb.toString();
    }
}