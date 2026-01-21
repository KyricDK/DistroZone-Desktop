package services;

import config.DatabaseConnection;
import models.User;
import utils.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;


public class AuthService {
    
    private Connection conn;
    
    public AuthService() {
        this.conn = DatabaseConnection.getInstance().getConnection();
    }
    

    public User login(String username, String password) {
        String sql = "SELECT u.*, k.nama, k.no_telepon, k.foto_karyawan " +
                     "FROM users u " +
                     "JOIN karyawan k ON u.id_karyawan = k.id_karyawan " +
                     "WHERE u.username = ?";
        
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                String hashedPassword = rs.getString("password");
                
                // Verifikasi password
                if (PasswordUtil.verifyPassword(password, hashedPassword)) {
                    // Buat object User
                    User user = new User(
                        rs.getInt("id_user"),
                        rs.getInt("id_karyawan"),
                        rs.getString("username"),
                        rs.getString("role"),
                        rs.getString("nama"),
                        rs.getString("no_telepon"),
                        rs.getString("foto_karyawan")
                    );
                    
                    rs.close();
                    ps.close();
                    
                    return user;
                }
            }
            
            rs.close();
            ps.close();
            
        } catch (SQLException e) {
            System.err.println("❌ Error login: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    

    public boolean isUsernameExists(String username) {
        String sql = "SELECT COUNT(*) as total FROM users WHERE username = ?";
        
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                int total = rs.getInt("total");
                rs.close();
                ps.close();
                return total > 0;
            }
            
            rs.close();
            ps.close();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return false;
    }
}