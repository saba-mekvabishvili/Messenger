package messenger.db;

import messenger.exception.UsernameTakenException;
import messenger.model.User;

import java.sql.*;

public class UserDao {
    private Database db;

    public UserDao(Database db) {
        this.db = db;
    }

    public User register(String username, String password)
            throws SQLException, UsernameTakenException {
        String sql = "INSERT INTO users (username, password) VALUES (?, ?)";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return findById(keys.getInt(1));
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new UsernameTakenException(username);
        }
    }

    public User findByUsername(String username) throws SQLException{
        String sql = "SELECT id, username, password, created_at FROM users WHERE username = ?";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)){
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()){
                if (rs.next()){
                    return map(rs);
                } else{
                    return null;
                }
            }
        }
    }

    public User findById(int id) throws SQLException {
        String sql = "SELECT id, username, password, created_at FROM users WHERE id = ?";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public User checkLogin(String username, String password) throws SQLException {
        User user = findByUsername(username);
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }

    private User map(ResultSet rs) throws SQLException{
        return new User(
                rs.getInt("id"),
                rs.getString("username"),
                rs.getString("password"),
                rs.getTimestamp("created_at").toLocalDateTime());
    }
}