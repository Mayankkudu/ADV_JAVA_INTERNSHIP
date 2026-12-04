import java.sql.*;

class JDBCConnection {

    public static void main(String args[]) {
        try {
            String url = "jdbc:mysql://localhost:3306/studentdb";

            String user = "root";

            String password = "root";

            Connection con = DriverManager.getConnection(url, user, password);

            System.out.println("database connected successfully");

            con.close();

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}