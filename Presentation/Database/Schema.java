package inventory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Schema {

    public static void main(String[] args) {
        String url = "jdbc:sqlite:inventory.db";

        try (Connection conn = DriverManager.getConnection(url)) {

            Statement stmt = conn.createStatement();
            ResultSet tables = stmt.executeQuery(
                "SELECT name FROM sqlite_master WHERE type='table' ORDER BY name"
            );

            List<String> tableNames = new ArrayList<>();
            while (tables.next()) {
                tableNames.add(tables.getString("name"));
            }

            System.out.println("SQLite version (via JDBC)");
            System.out.println("Connected to: " + url);
            System.out.println();

            for (String tableName : tableNames) {

                // ── DESCRIBE table ──────────────────────────────────────
                Statement s3 = conn.createStatement();
                ResultSet columns = s3.executeQuery("PRAGMA table_info(" + tableName + ")");

                List<String[]> colDefs = new ArrayList<>();
                while (columns.next()) {
                    colDefs.add(new String[]{
                        columns.getString("name"),
                        columns.getString("type"),
                        columns.getInt("notnull")  == 1 ? "NO"  : "YES",
                        columns.getInt("pk")        == 1 ? "PRI" : "",
                        columns.getString("dflt_value") != null ? columns.getString("dflt_value") : "NULL"
                    });
                }

                System.out.println("Table: " + tableName);
                printDescribe(colDefs);

                // ── SELECT * ─────────────────────────────────────────────
                Statement s4 = conn.createStatement();
                ResultSet rows = s4.executeQuery("SELECT * FROM " + tableName);
                ResultSetMetaData meta = rows.getMetaData();
                int colCount = meta.getColumnCount();

                List<String[]> records = new ArrayList<>();
                while (rows.next()) {
                    String[] record = new String[colCount];
                    for (int i = 0; i < colCount; i++) {
                        String val = rows.getString(i + 1);
                        record[i] = (val != null) ? val : "NULL";
                    }
                    records.add(record);
                }

                String[] headers = new String[colCount];
                for (int i = 0; i < colCount; i++) {
                    headers[i] = meta.getColumnName(i + 1);
                }

                printTable(headers, records);

                int rowCount = records.size();
                System.out.println(rowCount + " row" + (rowCount != 1 ? "s" : "") + " in set\n");
            }

        } catch (SQLException e) {
            System.out.println("ERROR " + e.getErrorCode() + " (" + e.getSQLState() + "): " + e.getMessage());
        }
    }

    // ── Prints MySQL-style DESCRIBE output ───────────────────────────────────
    private static void printDescribe(List<String[]> colDefs) {
        String[] descHeaders = {"Field", "Type", "Null", "Key", "Default"};
        int[] widths = new int[descHeaders.length];

        for (int i = 0; i < descHeaders.length; i++) {
            widths[i] = descHeaders[i].length();
        }

        for (String[] col : colDefs) {
            for (int i = 0; i < col.length; i++) {
                if (col[i].length() > widths[i]) widths[i] = col[i].length();
            }
        }

        String separator = buildSeparator(widths);
        System.out.println(separator);
        System.out.println(buildRow(descHeaders, widths));
        System.out.println(separator);
        for (String[] col : colDefs) {
            System.out.println(buildRow(col, widths));
        }
        System.out.println(separator);
        System.out.println(colDefs.size() + " row" + (colDefs.size() != 1 ? "s" : "") + " in set\n");
    }

    // ── Prints MySQL-style SELECT table output ───────────────────────────────
    private static void printTable(String[] headers, List<String[]> records) {
        int colCount = headers.length;
        int[] widths = new int[colCount];

        for (int i = 0; i < colCount; i++) {
            widths[i] = headers[i].length();
        }

        for (String[] record : records) {
            for (int i = 0; i < colCount; i++) {
                if (record[i].length() > widths[i]) widths[i] = record[i].length();
            }
        }

        String separator = buildSeparator(widths);
        System.out.println(separator);
        System.out.println(buildRow(headers, widths));
        System.out.println(separator);

        if (records.isEmpty()) {
            System.out.println("| " + centerText("Empty set", totalWidth(widths)) + " |");
        } else {
            for (String[] record : records) {
                System.out.println(buildRow(record, widths));
            }
        }

        System.out.println(separator);
    }

    // ── Helpers ──────────────────────────────────────────────────────────────
    private static String buildSeparator(int[] widths) {
        StringBuilder sb = new StringBuilder("+");
        for (int w : widths) {
            sb.append("-".repeat(w + 2)).append("+");
        }
        return sb.toString();
    }

    private static String buildRow(String[] values, int[] widths) {
        StringBuilder sb = new StringBuilder("|");
        for (int i = 0; i < values.length; i++) {
            sb.append(String.format(" %-" + widths[i] + "s |", values[i]));
        }
        return sb.toString();
    }

    private static int totalWidth(int[] widths) {
        int total = 0;
        for (int w : widths) total += w + 3;
        return total - 1;
    }

    private static String centerText(String text, int width) {
        int pad = (width - text.length()) / 2;
        return " ".repeat(Math.max(0, pad)) + text;
    }
}
