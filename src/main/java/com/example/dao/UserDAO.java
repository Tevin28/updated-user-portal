package com.example.dao;

import com.example.model.User;
import java.sql.*;
import java.util.*;
import org.mindrot.jbcrypt.BCrypt;

public class UserDAO {

    private final DBConnection db;
    private static final String SECRET_KEY = "userPortalKey1234"; // AES key

    public UserDAO(DBConnection db) {
        this.db = db;
    }

    // FIND USER BY USERNAME
    public Optional<User> findByUsername(String username) throws SQLException {
        String sql = "SELECT id, username, email, full_name, password_hash, role, " +
                     "CAST(AES_DECRYPT(phone_enc, ?) AS CHAR) AS phone, " +
                     "CAST(AES_DECRYPT(address_enc, ?) AS CHAR) AS address, " +
                     "profile_pic, created_at, updated_at " +
                     "FROM users WHERE username = ?";
        try (Connection con = db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, SECRET_KEY); // phone
            ps.setString(2, SECRET_KEY); // address
            ps.setString(3, username);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(map(rs));
                }
            }
        }
        return Optional.empty();
    }

    // CREATE USER
    public void create(User user) throws SQLException {
        String sql = "INSERT INTO users " +
                     "(username, email, full_name, password_hash, role, phone_enc, address_enc, profile_pic, created_at, updated_at) " +
                     "VALUES (?, ?, ?, ?, ?, AES_ENCRYPT(?, ?), AES_ENCRYPT(?, ?), ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)";
        try (Connection con = db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, user.getUsername());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getFullName());
            ps.setString(4, user.getPasswordHash());
            ps.setString(5, user.getRole());
            ps.setString(6, user.getPhone());
            ps.setString(7, SECRET_KEY);
            ps.setString(8, user.getAddress());
            ps.setString(9, SECRET_KEY);
            ps.setString(10, user.getProfilePic());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) user.setId(rs.getInt(1));
            }
        }
    }

    // UPDATE PROFILE
    public void updateProfile(User user) throws SQLException {
        String sql = "UPDATE users SET " +
                     "full_name = ?, " +
                     "phone_enc = AES_ENCRYPT(?, ?), " +
                     "address_enc = AES_ENCRYPT(?, ?), " +
                     "profile_pic = ?, " +
                     "updated_at = CURRENT_TIMESTAMP " +
                     "WHERE id = ?";
        try (Connection con = db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, user.getFullName());
            ps.setString(2, user.getPhone());
            ps.setString(3, SECRET_KEY);
            ps.setString(4, user.getAddress());
            ps.setString(5, SECRET_KEY);
            ps.setString(6, user.getProfilePic());
            ps.setInt(7, user.getId());

            ps.executeUpdate();
        }
    }

    // UPDATE PASSWORD
    public void updatePassword(User user) throws SQLException {
        String sql = "UPDATE users SET password_hash = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        try (Connection con = db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, user.getPasswordHash());
            ps.setInt(2, user.getId());
            ps.executeUpdate();
        }
    }

    // AUTHENTICATE USER 
    public Optional<User> authenticate(String username, String plainPassword) throws SQLException {
        Optional<User> opt = findByUsername(username);
        if (opt.isPresent()) {
            User u = opt.get();
            if (BCrypt.checkpw(plainPassword, u.getPasswordHash())) return Optional.of(u);
        }
        return Optional.empty();
    }

    // GET USERS 
    public List<User> getUsers(String search, int offset, int limit) throws SQLException {
    	StringBuilder sql = new StringBuilder(
    		"SELECT id, username, email, full_name, password_hash, role, " +
    		"CAST(AES_DECRYPT(phone_enc, ?) AS CHAR) AS phone, " +
    		"CAST(AES_DECRYPT(address_enc, ?) AS CHAR) AS address, " +
    		"profile_pic, created_at, updated_at FROM users"
    	);

        boolean hasSearch = search != null && !search.trim().isEmpty();
        if (hasSearch) sql.append(" WHERE username LIKE ? OR email LIKE ?");
        sql.append(" ORDER BY id ASC LIMIT ? OFFSET ?");

        try (Connection con = db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            int idx = 1;
            ps.setString(idx++, SECRET_KEY);
            ps.setString(idx++, SECRET_KEY);

            if (hasSearch) {
                ps.setString(idx++, "%" + search + "%");
                ps.setString(idx++, "%" + search + "%");
            }

            ps.setInt(idx++, limit);
            ps.setInt(idx, offset);

            List<User> list = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
            return list;
        }
    }


    // GET USER COUNT
    public int getUserCount(String search) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM users");
        boolean hasSearch = search != null && !search.trim().isEmpty();
        if (hasSearch) {
            sql.append(" WHERE username LIKE ? OR email LIKE ?");
        }

        try (Connection con = db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            if (hasSearch) {
                ps.setString(1, "%" + search + "%");
                ps.setString(2, "%" + search + "%");
            }

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }


    // DELETE USER
    public void deleteUser(int userId) throws SQLException {
        try (Connection con = db.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM users WHERE id = ?")) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        }
    }

    // UPDATE USER ROLE
    public void updateUserRole(int userId, String role) throws SQLException {
        try (Connection con = db.getConnection();
             PreparedStatement ps = con.prepareStatement("UPDATE users SET role = ? WHERE id = ?")) {
            ps.setString(1, role);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    private User map(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getInt("id"));
        u.setUsername(rs.getString("username"));
        u.setEmail(rs.getString("email"));
        u.setFullName(rs.getString("full_name"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setRole(rs.getString("role"));
        
        // AES decryption
        try {
            String phone = rs.getString("phone");
            u.setPhone((phone != null) ? phone : "");
        } catch (SQLException e) {
            e.printStackTrace();
            u.setPhone("");
        }

        try {
            String address = rs.getString("address");
            u.setAddress((address != null) ? address : "");
        } catch (SQLException e) {
            e.printStackTrace();
            u.setAddress("");
        }

        u.setProfilePic(rs.getString("profile_pic"));
        
        try {
            u.setCreatedAt(rs.getTimestamp("created_at"));
        } catch (SQLException e) {
            u.setCreatedAt(null);
        }

        try {
            u.setUpdatedAt(rs.getTimestamp("updated_at"));
        } catch (SQLException e) {
            u.setUpdatedAt(null);
        }

        return u;
    }

}
