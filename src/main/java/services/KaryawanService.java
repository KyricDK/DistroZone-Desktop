package services;

import config.DatabaseConnection;
import models.Karyawan;
import utils.PasswordUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class KaryawanService {
    
    private Connection conn;
    
    public KaryawanService() {
        this.conn = DatabaseConnection.getInstance().getConnection();
    }
    
    /**
     * Tambah karyawan baru beserta akun user
     * @param karyawan Data karyawan
     * @param username Username untuk login
     * @param password Password untuk login
     * @param role Role user (admin/kasir_desktop/kasir_web)
     * @return true jika berhasil
     */
    public boolean tambahKaryawan(Karyawan karyawan, String username, String password, String role) {
        String sqlKaryawan = "INSERT INTO karyawan (nama, alamat, no_telepon, nik, foto_karyawan) " +
                             "VALUES (?, ?, ?, ?, ?)";
        String sqlUser = "INSERT INTO users (id_karyawan, username, password, role) " +
                        "VALUES (?, ?, ?, ?)";
        
        try {
            // Matikan autocommit untuk transaksi
            conn.setAutoCommit(false);
            
            // 1. Insert karyawan
            PreparedStatement psKaryawan = conn.prepareStatement(sqlKaryawan, Statement.RETURN_GENERATED_KEYS);
            psKaryawan.setString(1, karyawan.getNama());
            psKaryawan.setString(2, karyawan.getAlamat());
            psKaryawan.setString(3, karyawan.getNoTelepon());
            psKaryawan.setString(4, karyawan.getNik());
            psKaryawan.setString(5, karyawan.getFotoKaryawan());
            
            int affectedRows = psKaryawan.executeUpdate();
            
            if (affectedRows == 0) {
                conn.rollback();
                return false;
            }
            
            // Dapatkan ID karyawan yang baru dibuat
            ResultSet generatedKeys = psKaryawan.getGeneratedKeys();
            int idKaryawan = 0;
            if (generatedKeys.next()) {
                idKaryawan = generatedKeys.getInt(1);
            }
            
            // 2. Insert user
            PreparedStatement psUser = conn.prepareStatement(sqlUser);
            psUser.setInt(1, idKaryawan);
            psUser.setString(2, username);
            psUser.setString(3, PasswordUtil.hashPassword(password));
            psUser.setString(4, role);
            
            psUser.executeUpdate();
            
            // Commit transaksi
            conn.commit();
            conn.setAutoCommit(true);
            
            psKaryawan.close();
            psUser.close();
            
            return true;
            
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            System.err.println("❌ Error tambah karyawan: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Update data karyawan
     */
    public boolean updateKaryawan(Karyawan karyawan) {
        String sql = "UPDATE karyawan SET nama = ?, alamat = ?, no_telepon = ?, " +
                     "nik = ?, foto_karyawan = ? WHERE id_karyawan = ?";
        
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, karyawan.getNama());
            ps.setString(2, karyawan.getAlamat());
            ps.setString(3, karyawan.getNoTelepon());
            ps.setString(4, karyawan.getNik());
            ps.setString(5, karyawan.getFotoKaryawan());
            ps.setInt(6, karyawan.getIdKaryawan());
            
            int rows = ps.executeUpdate();
            ps.close();
            
            return rows > 0;
            
        } catch (SQLException e) {
            System.err.println("❌ Error update karyawan: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Hapus karyawan (cascade akan hapus user juga)
     */
    public boolean hapusKaryawan(int idKaryawan) {
        String sql = "DELETE FROM karyawan WHERE id_karyawan = ?";
        
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, idKaryawan);
            
            int rows = ps.executeUpdate();
            ps.close();
            
            return rows > 0;
            
        } catch (SQLException e) {
            System.err.println("❌ Error hapus karyawan: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Get karyawan by ID
     */
    public Karyawan getKaryawanById(int idKaryawan) {
        String sql = "SELECT * FROM karyawan WHERE id_karyawan = ?";
        
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, idKaryawan);
            
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                Karyawan k = new Karyawan();
                k.setIdKaryawan(rs.getInt("id_karyawan"));
                k.setNama(rs.getString("nama"));
                k.setAlamat(rs.getString("alamat"));
                k.setNoTelepon(rs.getString("no_telepon"));
                k.setNik(rs.getString("nik"));
                k.setFotoKaryawan(rs.getString("foto_karyawan"));
                k.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                
                rs.close();
                ps.close();
                return k;
            }
            
            rs.close();
            ps.close();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Get semua karyawan
     */
    public List<Karyawan> getAllKaryawan() {
        List<Karyawan> list = new ArrayList<>();
        String sql = "SELECT * FROM karyawan ORDER BY created_at DESC";
        
        try {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                Karyawan k = new Karyawan();
                k.setIdKaryawan(rs.getInt("id_karyawan"));
                k.setNama(rs.getString("nama"));
                k.setAlamat(rs.getString("alamat"));
                k.setNoTelepon(rs.getString("no_telepon"));
                k.setNik(rs.getString("nik"));
                k.setFotoKaryawan(rs.getString("foto_karyawan"));
                k.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                
                list.add(k);
            }
            
            rs.close();
            stmt.close();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return list;
    }
    
    /**
     * Cari karyawan (live search)
     */
    public List<Karyawan> cariKaryawan(String keyword) {
        List<Karyawan> list = new ArrayList<>();
        String sql = "SELECT * FROM karyawan WHERE nama LIKE ? OR nik LIKE ? " +
                     "ORDER BY nama ASC";
        
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            String searchPattern = "%" + keyword + "%";
            ps.setString(1, searchPattern);
            ps.setString(2, searchPattern);
            
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                Karyawan k = new Karyawan();
                k.setIdKaryawan(rs.getInt("id_karyawan"));
                k.setNama(rs.getString("nama"));
                k.setAlamat(rs.getString("alamat"));
                k.setNoTelepon(rs.getString("no_telepon"));
                k.setNik(rs.getString("nik"));
                k.setFotoKaryawan(rs.getString("foto_karyawan"));
                k.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                
                list.add(k);
            }
            
            rs.close();
            ps.close();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return list;
    }
    
    /**
     * Cek NIK sudah ada atau belum
     */
    public boolean isNikExists(String nik) {
        String sql = "SELECT COUNT(*) as total FROM karyawan WHERE nik = ?";
        
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, nik);
            
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                int total = rs.getInt("total");
                rs.close();
                ps.close();
                return total > 0;
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return false;
    }
}