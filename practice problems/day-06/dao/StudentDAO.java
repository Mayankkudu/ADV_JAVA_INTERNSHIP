import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {
    private final Connection conn;

    public StudentDAO(Connection conn) {
        this.conn = conn;
    }

    public boolean addStudent(Student s) throws SQLException {
        String sql = "INSERT INTO dao_students " +
            "(name, email, age, course, marks) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            bindStudent(ps, s);
            return ps.executeUpdate() == 1;
        }
    }

    public List<Student> getAllStudents() throws SQLException {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM dao_students ORDER BY id";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapStudent(rs));
            }
        }
        return list;
    }

    public Student findById(int id) throws SQLException {
        String sql = "SELECT * FROM dao_students WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapStudent(rs) : null;
            }
        }
    }

    public boolean updateStudent(Student s) throws SQLException {
        String sql = "UPDATE dao_students SET name=?, email=?, " +
            "age=?, course=?, marks=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            bindStudent(ps, s);
            ps.setInt(6, s.getId());
            return ps.executeUpdate() == 1;
        }
    }

    public boolean deleteStudent(int id) throws SQLException {
        String sql = "DELETE FROM dao_students WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        }
    }

    private void bindStudent(PreparedStatement ps, Student s)
            throws SQLException {
        ps.setString(1, s.getName());
        ps.setString(2, s.getEmail());
        ps.setInt(3, s.getAge());
        ps.setString(4, s.getCourse());
        ps.setDouble(5, s.getMarks());
    }

    private Student mapStudent(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.setId(rs.getInt("id"));
        s.setName(rs.getString("name"));
        s.setEmail(rs.getString("email"));
        s.setAge(rs.getInt("age"));
        s.setCourse(rs.getString("course"));
        s.setMarks(rs.getDouble("marks"));
        return s;
    }
}
