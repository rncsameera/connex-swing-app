package backend;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class SchoolDatabase {
    private Connection conn;

    public SchoolDatabase() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/connex_school", "root", "Bujjai@2002");
        } catch (ClassNotFoundException e) {
            throw new SQLException("JDBC Driver not found", e);
        }
    }

    public void close() { if (conn != null) try { conn.close(); } catch (Exception ignored) {} }

    // User (Parent)
    public String loginParent(String username, String password) {
        String sql = "SELECT parent_id FROM parents WHERE username=? AND password=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String id = rs.getString("parent_id");
                updateLastLogin(id);
                return id;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public void updateLastLogin(String parentId) {
        String sql = "UPDATE parents SET last_login=NOW() WHERE parent_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, parentId);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public boolean registerParent(Parent p) {
        String sql = "INSERT INTO parents (parent_id, username, password, name, email, phone) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getId());
            ps.setString(2, p.getUsername());
            ps.setString(3, p.getPassword());
            ps.setString(4, p.getName());
            ps.setString(5, p.getEmail());
            ps.setString(6, p.getPhone());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    // Student
    public boolean addStudent(Student s) {
        String sql = "INSERT INTO students (student_id, name, grade, age, parent_id) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getId());
            ps.setString(2, s.getName());
            ps.setString(3, s.getGrade());
            ps.setInt(4, s.getAge());
            ps.setString(5, s.getParentId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public List<Student> getStudentsByParent(String parentId) {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT student_id, name, grade, age FROM students WHERE parent_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, parentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Student(rs.getString("student_id"), rs.getString("name"), rs.getString("grade"), rs.getInt("age"), parentId));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Student> getAllStudents() {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT student_id, name, grade, age, parent_id FROM students ORDER BY student_id";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Student(rs.getString("student_id"), rs.getString("name"), rs.getString("grade"), rs.getInt("age"), rs.getString("parent_id")));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // Notifications
    public void addNotification(String id, String message) {
        String sql = "INSERT INTO notifications (notification_id, message) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, message);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public List<String> getNotifications() {
        List<String> list = new ArrayList<>();
        String sql = "SELECT message FROM notifications ORDER BY posted_at DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(rs.getString("message"));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean deleteNotification(String message) {
        String sql = "DELETE FROM notifications WHERE message=? LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, message);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    // Messaging (Parent to Admin, Admin to Parent)
    public void sendMessage(String id, String parentId, String sender, String message) {
        String sql = "INSERT INTO messages (message_id, parent_id, sender, message) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, parentId);
            ps.setString(3, sender);
            ps.setString(4, message);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public List<String> getConversation(String parentId) {
        List<String> list = new ArrayList<>();
        String sql = "SELECT sender, message, sent_at FROM messages WHERE parent_id=? ORDER BY sent_at ASC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, parentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add("[" + rs.getTimestamp("sent_at") + "] " + rs.getString("sender") + ": " + rs.getString("message"));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<String> getParentMessagesForAdmin() {
        List<String> list = new ArrayList<>();
        String sql = "SELECT parent_id, message, sent_at FROM messages WHERE sender='Parent' ORDER BY sent_at DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add("[" + rs.getTimestamp("sent_at") + "] Parent " + rs.getString("parent_id") + ": " + rs.getString("message"));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean deleteMessage(String parentId, String message) {
        String sql = "DELETE FROM messages WHERE parent_id=? AND message=? AND sender='Parent' LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, parentId);
            ps.setString(2, message);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    // Child Requests (pending approval)
    public boolean addChildRequest(String requestId, String parentId, String name, String grade, int age) {
        String sql = "INSERT INTO child_requests (request_id, parent_id, name, grade, age, status) VALUES (?, ?, ?, ?, ?, 'Pending')";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, requestId);
            ps.setString(2, parentId);
            ps.setString(3, name);
            ps.setString(4, grade);
            ps.setInt(5, age);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public List<ChildRequest> getPendingChildRequests() {
        List<ChildRequest> list = new ArrayList<>();
        String sql = "SELECT request_id, parent_id, name, grade, age, status, requested_at FROM child_requests WHERE status='Pending' ORDER BY requested_at DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new ChildRequest(
                        rs.getString("request_id"),
                        rs.getString("parent_id"),
                        rs.getString("name"),
                        rs.getString("grade"),
                        rs.getInt("age"),
                        rs.getString("status"),
                        rs.getTimestamp("requested_at")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean approveChildRequest(String requestId) {
        String fetchSql = "SELECT parent_id, name, grade, age FROM child_requests WHERE request_id=?";
        String updateSql = "UPDATE child_requests SET status='Approved' WHERE request_id=?";
        String insertSql = "INSERT INTO students (student_id, name, grade, age, parent_id) VALUES (?, ?, ?, ?, ?)";
        try {
            conn.setAutoCommit(false);
            String parentId = null, name = null, grade = null; int age = 0;
            try (PreparedStatement ps = conn.prepareStatement(fetchSql)) {
                ps.setString(1, requestId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    parentId = rs.getString("parent_id");
                    name = rs.getString("name");
                    grade = rs.getString("grade");
                    age = rs.getInt("age");
                } else { conn.rollback(); return false; }
            }
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setString(1, UUID.randomUUID().toString().substring(0, 8).toUpperCase());
                ps.setString(2, name); ps.setString(3, grade); ps.setInt(4, age); ps.setString(5, parentId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                ps.setString(1, requestId); ps.executeUpdate();
            }
            conn.commit(); return true;
        } catch (SQLException e) {
            e.printStackTrace();
            try { conn.rollback(); } catch (SQLException ex) {}
            return false;
        } finally {
            try { conn.setAutoCommit(true); } catch (SQLException ignored) {}
        }
    }

    public boolean rejectChildRequest(String requestId) {
        String sql = "UPDATE child_requests SET status='Rejected' WHERE request_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, requestId); return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public List<Student> getApprovedStudentsByParent(String parentId) {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT student_id, name, grade, age FROM students WHERE parent_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, parentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Student(rs.getString("student_id"), rs.getString("name"), rs.getString("grade"), rs.getInt("age"), parentId));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
}