import java.sql.*;

public class InsertStudent {

    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/studentdb";
        String user = "root";
        String password = "root";

        String nextIdSql = "SELECT COALESCE(MAX(id), 0) + 1 FROM students";
        String insertSql = "INSERT INTO students (id, name, age, email) VALUES (?, ?, ?, ?)";

        try (Connection con = DriverManager.getConnection(url, user, password);
                Statement st = con.createStatement();
                ResultSet rs = st.executeQuery(nextIdSql);
                PreparedStatement ps = con.prepareStatement(insertSql)) {

            int nextId = rs.next() ? rs.getInt(1) : 1;

            ps.setInt(1, nextId);
            ps.setString(2, "tanuuu");
            ps.setInt(3, 50);
            ps.setString(4, "tanuu@gmail.com");

            ps.executeUpdate();

            System.out.println("record inserted successfully with id = " + nextId);

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}
