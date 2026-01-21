package services;

import config.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;


public class LaporanService {
    
    private Connection conn;
    
    public LaporanService() {
        this.conn = DatabaseConnection.getInstance().getConnection();
    }
    
    /**
     * Class untuk menyimpan data laporan
     */
    public static class DataLaporan {
        public int totalTransaksi;
        public BigDecimal totalPendapatan;
        public BigDecimal totalHPP;          // Harga Pokok Penjualan
        public BigDecimal labaKotor;         // totalPendapatan - totalHPP
        public BigDecimal persentaseLaba;
        
        public DataLaporan() {
            this.totalTransaksi = 0;
            this.totalPendapatan = BigDecimal.ZERO;
            this.totalHPP = BigDecimal.ZERO;
            this.labaKotor = BigDecimal.ZERO;
            this.persentaseLaba = BigDecimal.ZERO;
        }
    }
    
    /**
     * Get laporan untuk kasir tertentu
     */
    public DataLaporan getLaporanKasir(int idUser, LocalDateTime startDate, LocalDateTime endDate) {
        DataLaporan laporan = new DataLaporan();
        
        String sql = "SELECT " +
                     "COUNT(DISTINCT t.id_transaksi) as total_transaksi, " +
                     "SUM(dt.subtotal) as total_pendapatan, " +
                     "SUM(dt.harga_pokok_saat_ini * dt.jumlah) as total_hpp " +
                     "FROM transaksi t " +
                     "JOIN detail_transaksi dt ON t.id_transaksi = dt.id_transaksi " +
                     "WHERE t.id_user = ? " +
                     "AND t.status_transaksi = 'completed' " +
                     "AND t.tanggal_transaksi BETWEEN ? AND ?";
        
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, idUser);
            ps.setTimestamp(2, Timestamp.valueOf(startDate));
            ps.setTimestamp(3, Timestamp.valueOf(endDate));
            
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                laporan.totalTransaksi = rs.getInt("total_transaksi");
                laporan.totalPendapatan = rs.getBigDecimal("total_pendapatan") != null ? 
                                         rs.getBigDecimal("total_pendapatan") : BigDecimal.ZERO;
                laporan.totalHPP = rs.getBigDecimal("total_hpp") != null ? 
                                  rs.getBigDecimal("total_hpp") : BigDecimal.ZERO;
                
                // Hitung laba kotor
                laporan.labaKotor = laporan.totalPendapatan.subtract(laporan.totalHPP);
                
                // Hitung persentase laba
                if (laporan.totalPendapatan.compareTo(BigDecimal.ZERO) > 0) {
                    laporan.persentaseLaba = laporan.labaKotor
                        .divide(laporan.totalPendapatan, 4, BigDecimal.ROUND_HALF_UP)
                        .multiply(BigDecimal.valueOf(100));
                }
            }
            
            rs.close();
            ps.close();
            
        } catch (SQLException e) {
            System.err.println("❌ Error laporan kasir: " + e.getMessage());
            e.printStackTrace();
        }
        
        return laporan;
    }
    
    /**
     * Get laporan untuk semua kasir (admin)
     */
    public DataLaporan getLaporanAdmin(LocalDateTime startDate, LocalDateTime endDate) {
        DataLaporan laporan = new DataLaporan();
        
        String sql = "SELECT " +
                     "COUNT(DISTINCT t.id_transaksi) as total_transaksi, " +
                     "SUM(dt.subtotal) as total_pendapatan, " +
                     "SUM(dt.harga_pokok_saat_ini * dt.jumlah) as total_hpp " +
                     "FROM transaksi t " +
                     "JOIN detail_transaksi dt ON t.id_transaksi = dt.id_transaksi " +
                     "WHERE t.status_transaksi = 'completed' " +
                     "AND t.tanggal_transaksi BETWEEN ? AND ?";
        
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setTimestamp(1, Timestamp.valueOf(startDate));
            ps.setTimestamp(2, Timestamp.valueOf(endDate));
            
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                laporan.totalTransaksi = rs.getInt("total_transaksi");
                laporan.totalPendapatan = rs.getBigDecimal("total_pendapatan") != null ? 
                                         rs.getBigDecimal("total_pendapatan") : BigDecimal.ZERO;
                laporan.totalHPP = rs.getBigDecimal("total_hpp") != null ? 
                                  rs.getBigDecimal("total_hpp") : BigDecimal.ZERO;
                
                laporan.labaKotor = laporan.totalPendapatan.subtract(laporan.totalHPP);
                
                if (laporan.totalPendapatan.compareTo(BigDecimal.ZERO) > 0) {
                    laporan.persentaseLaba = laporan.labaKotor
                        .divide(laporan.totalPendapatan, 4, BigDecimal.ROUND_HALF_UP)
                        .multiply(BigDecimal.valueOf(100));
                }
            }
            
            rs.close();
            ps.close();
            
        } catch (SQLException e) {
            System.err.println("❌ Error laporan admin: " + e.getMessage());
            e.printStackTrace();
        }
        
        return laporan;
    }
    
    /**
     * Get laporan per kasir (untuk admin)
     */
    public Map<String, DataLaporan> getLaporanPerKasir(LocalDateTime startDate, LocalDateTime endDate) {
        Map<String, DataLaporan> laporanMap = new HashMap<>();
        
        String sql = "SELECT " +
                     "k.nama as nama_kasir, " +
                     "COUNT(DISTINCT t.id_transaksi) as total_transaksi, " +
                     "SUM(dt.subtotal) as total_pendapatan, " +
                     "SUM(dt.harga_pokok_saat_ini * dt.jumlah) as total_hpp " +
                     "FROM transaksi t " +
                     "JOIN detail_transaksi dt ON t.id_transaksi = dt.id_transaksi " +
                     "JOIN users u ON t.id_user = u.id_user " +
                     "JOIN karyawan k ON u.id_karyawan = k.id_karyawan " +
                     "WHERE t.status_transaksi = 'completed' " +
                     "AND t.tanggal_transaksi BETWEEN ? AND ? " +
                     "GROUP BY k.id_karyawan, k.nama " +
                     "ORDER BY total_pendapatan DESC";
        
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setTimestamp(1, Timestamp.valueOf(startDate));
            ps.setTimestamp(2, Timestamp.valueOf(endDate));
            
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                String namaKasir = rs.getString("nama_kasir");
                DataLaporan laporan = new DataLaporan();
                
                laporan.totalTransaksi = rs.getInt("total_transaksi");
                laporan.totalPendapatan = rs.getBigDecimal("total_pendapatan") != null ? 
                                         rs.getBigDecimal("total_pendapatan") : BigDecimal.ZERO;
                laporan.totalHPP = rs.getBigDecimal("total_hpp") != null ? 
                                  rs.getBigDecimal("total_hpp") : BigDecimal.ZERO;
                
                laporan.labaKotor = laporan.totalPendapatan.subtract(laporan.totalHPP);
                
                if (laporan.totalPendapatan.compareTo(BigDecimal.ZERO) > 0) {
                    laporan.persentaseLaba = laporan.labaKotor
                        .divide(laporan.totalPendapatan, 4, BigDecimal.ROUND_HALF_UP)
                        .multiply(BigDecimal.valueOf(100));
                }
                
                laporanMap.put(namaKasir, laporan);
            }
            
            rs.close();
            ps.close();
            
        } catch (SQLException e) {
            System.err.println("❌ Error laporan per kasir: " + e.getMessage());
            e.printStackTrace();
        }
        
        return laporanMap;
    }
    
    /**
     * Get produk terlaris
     */
    public Map<String, Integer> getProdukTerlaris(LocalDateTime startDate, LocalDateTime endDate, int limit) {
        Map<String, Integer> produkMap = new HashMap<>();
        
        String sql = "SELECT " +
                     "CONCAT(k.merek_kaos, ' - ', k.warna_kaos, ' (', k.size, ')') as nama_produk, " +
                     "SUM(dt.jumlah) as total_terjual " +
                     "FROM detail_transaksi dt " +
                     "JOIN kaos k ON dt.id_kaos = k.id_kaos " +
                     "JOIN transaksi t ON dt.id_transaksi = t.id_transaksi " +
                     "WHERE t.status_transaksi = 'completed' " +
                     "AND t.tanggal_transaksi BETWEEN ? AND ? " +
                     "GROUP BY k.id_kaos, nama_produk " +
                     "ORDER BY total_terjual DESC " +
                     "LIMIT ?";
        
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setTimestamp(1, Timestamp.valueOf(startDate));
            ps.setTimestamp(2, Timestamp.valueOf(endDate));
            ps.setInt(3, limit);
            
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                String namaProduk = rs.getString("nama_produk");
                int totalTerjual = rs.getInt("total_terjual");
                produkMap.put(namaProduk, totalTerjual);
            }
            
            rs.close();
            ps.close();
            
        } catch (SQLException e) {
            System.err.println("❌ Error produk terlaris: " + e.getMessage());
            e.printStackTrace();
        }
        
        return produkMap;
    }
    
    /**
     * Get statistik penjualan per hari dalam periode tertentu
     */
    public Map<String, BigDecimal> getPenjualanPerHari(LocalDateTime startDate, LocalDateTime endDate) {
        Map<String, BigDecimal> penjualanMap = new HashMap<>();
        
        String sql = "SELECT " +
                     "DATE(tanggal_transaksi) as tanggal, " +
                     "SUM(total_harga) as total_penjualan " +
                     "FROM transaksi " +
                     "WHERE status_transaksi = 'completed' " +
                     "AND tanggal_transaksi BETWEEN ? AND ? " +
                     "GROUP BY DATE(tanggal_transaksi) " +
                     "ORDER BY tanggal ASC";
        
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setTimestamp(1, Timestamp.valueOf(startDate));
            ps.setTimestamp(2, Timestamp.valueOf(endDate));
            
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                String tanggal = rs.getDate("tanggal").toString();
                BigDecimal totalPenjualan = rs.getBigDecimal("total_penjualan");
                penjualanMap.put(tanggal, totalPenjualan);
            }
            
            rs.close();
            ps.close();
            
        } catch (SQLException e) {
            System.err.println("❌ Error penjualan per hari: " + e.getMessage());
            e.printStackTrace();
        }
        
        return penjualanMap;
    }
}