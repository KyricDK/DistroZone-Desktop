package services;

import config.DatabaseConnection;
import models.Kaos;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class KaosService {
    
    private Connection conn;
    
    public KaosService() {
        this.conn = DatabaseConnection.getInstance().getConnection();
    }
    
    /**
     * Tambah kaos baru
     */
    public boolean tambahKaos(Kaos kaos) {
        String sql = "INSERT INTO kaos (merek_kaos, type_kaos, warna_kaos, size, " +
                     "harga_jual, harga_pokok, stok_kaos, foto_kaos) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, kaos.getMerekKaos());
            ps.setString(2, kaos.getTypeKaos());
            ps.setString(3, kaos.getWarnaKaos());
            ps.setString(4, kaos.getSize());
            ps.setBigDecimal(5, kaos.getHargaJual());
            ps.setBigDecimal(6, kaos.getHargaPokok());
            ps.setInt(7, kaos.getStokKaos());
            ps.setString(8, kaos.getFotoKaos());
            
            int rows = ps.executeUpdate();
            ps.close();
            
            return rows > 0;
            
        } catch (SQLException e) {
            System.err.println("❌ Error tambah kaos: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Update kaos
     */
    public boolean updateKaos(Kaos kaos) {
        String sql = "UPDATE kaos SET merek_kaos = ?, type_kaos = ?, warna_kaos = ?, " +
                     "size = ?, harga_jual = ?, harga_pokok = ?, stok_kaos = ?, " +
                     "foto_kaos = ? WHERE id_kaos = ?";
        
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, kaos.getMerekKaos());
            ps.setString(2, kaos.getTypeKaos());
            ps.setString(3, kaos.getWarnaKaos());
            ps.setString(4, kaos.getSize());
            ps.setBigDecimal(5, kaos.getHargaJual());
            ps.setBigDecimal(6, kaos.getHargaPokok());
            ps.setInt(7, kaos.getStokKaos());
            ps.setString(8, kaos.getFotoKaos());
            ps.setInt(9, kaos.getIdKaos());
            
            int rows = ps.executeUpdate();
            ps.close();
            
            return rows > 0;
            
        } catch (SQLException e) {
            System.err.println("❌ Error update kaos: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Hapus kaos
     */
    public boolean hapusKaos(int idKaos) {
        String sql = "DELETE FROM kaos WHERE id_kaos = ?";
        
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, idKaos);
            
            int rows = ps.executeUpdate();
            ps.close();
            
            return rows > 0;
            
        } catch (SQLException e) {
            System.err.println("❌ Error hapus kaos: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Get kaos by ID
     */
    public Kaos getKaosById(int idKaos) {
        String sql = "SELECT * FROM kaos WHERE id_kaos = ?";
        
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, idKaos);
            
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                Kaos k = new Kaos();
                k.setIdKaos(rs.getInt("id_kaos"));
                k.setMerekKaos(rs.getString("merek_kaos"));
                k.setTypeKaos(rs.getString("type_kaos"));
                k.setWarnaKaos(rs.getString("warna_kaos"));
                k.setSize(rs.getString("size"));
                k.setHargaJual(rs.getBigDecimal("harga_jual"));
                k.setHargaPokok(rs.getBigDecimal("harga_pokok"));
                k.setStokKaos(rs.getInt("stok_kaos"));
                k.setFotoKaos(rs.getString("foto_kaos"));
                k.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                k.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
                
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
     * Get semua kaos
     */
    public List<Kaos> getAllKaos() {
        List<Kaos> list = new ArrayList<>();
        String sql = "SELECT * FROM kaos ORDER BY merek_kaos, warna_kaos, size";
        
        try {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                Kaos k = new Kaos();
                k.setIdKaos(rs.getInt("id_kaos"));
                k.setMerekKaos(rs.getString("merek_kaos"));
                k.setTypeKaos(rs.getString("type_kaos"));
                k.setWarnaKaos(rs.getString("warna_kaos"));
                k.setSize(rs.getString("size"));
                k.setHargaJual(rs.getBigDecimal("harga_jual"));
                k.setHargaPokok(rs.getBigDecimal("harga_pokok"));
                k.setStokKaos(rs.getInt("stok_kaos"));
                k.setFotoKaos(rs.getString("foto_kaos"));
                k.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                k.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
                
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
     * Cari kaos (live search)
     */
    public List<Kaos> cariKaos(String keyword) {
        List<Kaos> list = new ArrayList<>();
        String sql = "SELECT * FROM kaos WHERE merek_kaos LIKE ? OR warna_kaos LIKE ? " +
                     "OR size LIKE ? ORDER BY merek_kaos ASC";
        
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            String searchPattern = "%" + keyword + "%";
            ps.setString(1, searchPattern);
            ps.setString(2, searchPattern);
            ps.setString(3, searchPattern);
            
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                Kaos k = new Kaos();
                k.setIdKaos(rs.getInt("id_kaos"));
                k.setMerekKaos(rs.getString("merek_kaos"));
                k.setTypeKaos(rs.getString("type_kaos"));
                k.setWarnaKaos(rs.getString("warna_kaos"));
                k.setSize(rs.getString("size"));
                k.setHargaJual(rs.getBigDecimal("harga_jual"));
                k.setHargaPokok(rs.getBigDecimal("harga_pokok"));
                k.setStokKaos(rs.getInt("stok_kaos"));
                k.setFotoKaos(rs.getString("foto_kaos"));
                k.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                k.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
                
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
     * Update stok kaos
     */
    public boolean updateStok(int idKaos, int jumlah) {
        String sql = "UPDATE kaos SET stok_kaos = stok_kaos + ? WHERE id_kaos = ?";
        
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, jumlah); // bisa positif (tambah) atau negatif (kurang)
            ps.setInt(2, idKaos);
            
            int rows = ps.executeUpdate();
            ps.close();
            
            return rows > 0;
            
        } catch (SQLException e) {
            System.err.println("❌ Error update stok: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Cek stok tersedia
     */
    public boolean cekStok(int idKaos, int jumlahDibutuhkan) {
        Kaos kaos = getKaosById(idKaos);
        return kaos != null && kaos.getStokKaos() >= jumlahDibutuhkan;
    }
}