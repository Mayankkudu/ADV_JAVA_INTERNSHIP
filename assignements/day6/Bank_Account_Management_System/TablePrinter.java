import java.sql.*;
import java.util.*;

// Dynamic table headings from ResultSetMetaData. Timestamp is retrieved explicitly.
public final class TablePrinter {
    private TablePrinter() { }
    public static void print(ResultSet rs) throws SQLException {
        ResultSetMetaData md = rs.getMetaData();
        int n = md.getColumnCount();
        String[] headers = new String[n];
        int[] widths = new int[n];
        List<String[]> rows = new ArrayList<>();
        for (int i=0;i<n;i++) {
            headers[i]=md.getColumnLabel(i+1);
            widths[i]=headers[i].length();
        }
        while (rs.next()) {
            String[] row = new String[n];
            for (int i=0;i<n;i++) {
                Object value = switch (md.getColumnType(i+1)) {
                    case Types.DECIMAL, Types.NUMERIC -> rs.getBigDecimal(i+1);
                    case Types.DATE -> rs.getDate(i+1);
                    case Types.TIMESTAMP -> rs.getTimestamp(i+1);
                    default -> rs.getString(i+1);
                };
                row[i]=value==null?"NULL":value.toString();
                widths[i]=Math.max(widths[i],row[i].length());
            }
            rows.add(row);
        }
        printRow(headers,widths);
        System.out.println("-".repeat(Arrays.stream(widths).sum()+3*(n-1)));
        for (String[] row: rows) printRow(row,widths);
        if (rows.isEmpty()) System.out.println("No records found.");
    }
    private static void printRow(String[] row,int[] widths) {
        for(int i=0;i<row.length;i++) {
            if(i>0) System.out.print(" | ");
            System.out.printf("%-"+widths[i]+"s",row[i]);
        }
        System.out.println();
    }
}
