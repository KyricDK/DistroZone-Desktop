package services;

import config.DatabaseConnection;
import models.Transaksi;
import models.DetailTransaksi;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Service untuk proses transaksi (offline & online)
 */
public class TransaksiService {
    
    private Connection conn;
    private KaosService kaosService;
    
    public TransaksiService() {
        this.conn = DatabaseConnection.getInstance().getConnection();
        this.kaosService = new KaosService();
    }
    
    /**
     * Generate kode transaksi unik
     * Format: TRX-YYYYMMDD-XXX
     */
    public String generateKodeTransaksi() {
        String today = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String prefix = "TRX-" + today + "-";
        
        String sql = "SELECT COUNT(*) as total FROM transaksi " +
                     "WHERE DATE(tanggal_transaksi) = CURDATE()";
        
        try {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            int count = 0;
            if (rs.next()) {
                count = rs.getInt("total") + 1;
            }
            
            rs.close();
            stmt.close();
            
            return prefix + String.format("%03d", count);
            
        } catch (SQLException e) {
            e.printStackTrace();
            return prefix + "001";
        }
    }
    
    /**
     * Buat transaksi OFFLINE (kasir desktop)
     */
    public boolean buatTransaksiOffline(int idUser, List<DetailTransaksi> items, 
                                       String metodePembayaran, BigDecimal jumlahBayar) {
        try {
            conn.setAutoCommit(false);
            
            // 1. Hitung total
            BigDecimal totalHarga = BigDecimal.ZERO;
            for (DetailTransaksi item : items) {
                totalHarga = totalHarga.add(item.getSubtotal());
            }
            
            // 2. Generate kode transaksi
            String kodeTransaksi = generateKodeTransaksi();
            
            // 3. Insert transaksi
            String sqlTransaksi = "INSERT INTO transaksi (kode_transaksi, id_user, " +
                                 "jenis_transaksi, total_harga, status_transaksi, tanggal_transaksi) " +
                                 "VALUES (?, ?, 'offline', ?, 'completed', NOW())";
            
            PreparedStatement psTransaksi = conn.prepareStatement(sqlTransaksi, Statement.RETURN_GENERATED_KEYS);
            psTransaksi.setString(1, kodeTransaksi);
            psTransaksi.setInt(2, idUser);
            psTransaksi.setBigDecimal(3, totalHarga);
            psTransaksi.executeUpdate();
            
            ResultSet rsKeys = psTransaksi.getGeneratedKeys();
            int idTransaksi = 0;
            if (rsKeys.next()) {
                idTransaksi = rsKeys.getInt(1);
            }
            
            // 4. Insert detail transaksi & update stok
            String sqlDetail = "INSERT INTO detail_transaksi (id_transaksi, id_kaos, jumlah, " +
                              "harga_jual_saat_ini, harga_pokok_saat_ini, subtotal) " +
                              "VALUES (?, ?, ?, ?, ?, ?)";
            
            PreparedStatement psDetail = conn.prepareStatement(sqlDetail);
            
            for (DetailTransaksi item : items) {
                // Cek stok
                if (!kaosService.cekStok(item.getIdKaos(), item.getJumlah())) {
                    conn.rollback();
                    System.err.println("Stok tidak cukup untuk ID Kaos: " + item.getIdKaos());
                    return false;
                }
                
                // Insert detail
                psDetail.setInt(1, idTransaksi);
                psDetail.setInt(2, item.getIdKaos());
                psDetail.setInt(3, item.getJumlah());
                psDetail.setBigDecimal(4, item.getHargaJualSaatIni());
                psDetail.setBigDecimal(5, item.getHargaPokokSaatIni());
                psDetail.setBigDecimal(6, item.getSubtotal());
                psDetail.executeUpdate();
                
                // Update stok (kurangi)
                kaosService.updateStok(item.getIdKaos(), -item.getJumlah());
            }
            
            // 5. Insert pembayaran
            String sqlPembayaran = "INSERT INTO pembayaran (id_transaksi, metode_pembayaran, " +
                                  "jumlah_bayar, tanggal_bayar) VALUES (?, ?, ?, NOW())";
            
            PreparedStatement psPembayaran = conn.prepareStatement(sqlPembayaran);
            psPembayaran.setInt(1, idTransaksi);
            psPembayaran.setString(2, metodePembayaran);
            psPembayaran.setBigDecimal(3, jumlahBayar);
            psPembayaran.executeUpdate();
            
            // Commit
            conn.commit();
            conn.setAutoCommit(true);
            
            psTransaksi.close();
            psDetail.close();
            psPembayaran.close();
            
            return true;
            
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            System.err.println("❌ Error transaksi offline: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Get transaksi by ID
     */
    public Transaksi getTransaksiById(int idTransaksi) {
        String sql = "SELECT t.*, " +
                     "k.nama as nama_kasir, " +
                     "c.nama as nama_customer " +
                     "FROM transaksi t " +
                     "LEFT JOIN users u ON t.id_user = u.id_user " +
                     "LEFT JOIN karyawan k ON u.id_karyawan = k.id_karyawan " +
                     "LEFT JOIN customer c ON t.id_customer = c.id_customer " +
                     "WHERE t.id_transaksi = ?";
        
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, idTransaksi);
            
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                Transaksi t = new Transaksi();
                t.setIdTransaksi(rs.getInt("id_transaksi"));
                t.setKodeTransaksi(rs.getString("kode_transaksi"));
                t.setIdUser(rs.getObject("id_user", Integer.class));
                t.setIdCustomer(rs.getObject("id_customer", Integer.class));
                t.setJenisTransaksi(rs.getString("jenis_transaksi"));
                t.setTotalHarga(rs.getBigDecimal("total_harga"));
                t.setStatusTransaksi(rs.getString("status_transaksi"));
                t.setTanggalTransaksi(rs.getTimestamp("tanggal_transaksi").toLocalDateTime());
                t.setNamaKasir(rs.getString("nama_kasir"));
                t.setNamaCustomer(rs.getString("nama_customer"));
                
                rs.close();
                ps.close();
                return t;
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Get detail transaksi by ID transaksi
     */
    public List<DetailTransaksi> getDetailTransaksi(int idTransaksi) {
        List<DetailTransaksi> list = new ArrayList<>();
        String sql = "SELECT dt.*, k.merek_kaos, k.warna_kaos, k.size, k.type_kaos " +
                     "FROM detail_transaksi dt " +
                     "JOIN kaos k ON dt.id_kaos = k.id_kaos " +
                     "WHERE dt.id_transaksi = ?";
        
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, idTransaksi);
            
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                DetailTransaksi dt = new DetailTransaksi();
                dt.setIdDetail(rs.getInt("id_detail"));
                dt.setIdTransaksi(rs.getInt("id_transaksi"));
                dt.setIdKaos(rs.getInt("id_kaos"));
                dt.setJumlah(rs.getInt("jumlah"));
                dt.setHargaJualSaatIni(rs.getBigDecimal("harga_jual_saat_ini"));
                dt.setHargaPokokSaatIni(rs.getBigDecimal("harga_pokok_saat_ini"));
                dt.setSubtotal(rs.getBigDecimal("subtotal"));
                dt.setMerekKaos(rs.getString("merek_kaos"));
                dt.setWarnaKaos(rs.getString("warna_kaos"));
                dt.setSize(rs.getString("size"));
                dt.setTypeKaos(rs.getString("type_kaos"));
                
                list.add(dt);
            }
            
            rs.close();
            ps.close();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return list;
    }
    
    /**
     * Get transaksi by kasir (untuk laporan kasir)
     */
    public List<Transaksi> getTransaksiByKasir(int idUser, LocalDateTime startDate, LocalDateTime endDate) {
        List<Transaksi> list = new ArrayList<>();
        String sql = "SELECT * FROM transaksi " +
                     "WHERE id_user = ? " +
                     "AND tanggal_transaksi BETWEEN ? AND ? " +
                     "ORDER BY tanggal_transaksi DESC";
        
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, idUser);
            ps.setTimestamp(2, Timestamp.valueOf(startDate));
            ps.setTimestamp(3, Timestamp.valueOf(endDate));
            
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                Transaksi t = new Transaksi();
                t.setIdTransaksi(rs.getInt("id_transaksi"));
                t.setKodeTransaksi(rs.getString("kode_transaksi"));
                t.setJenisTransaksi(rs.getString("jenis_transaksi"));
                t.setTotalHarga(rs.getBigDecimal("total_harga"));
                t.setStatusTransaksi(rs.getString("status_transaksi"));
                t.setTanggalTransaksi(rs.getTimestamp("tanggal_transaksi").toLocalDateTime());
                
                list.add(t);
            }
            
            rs.close();
            ps.close();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return list;
    }
    
    /**
     * Get semua transaksi (untuk admin)
     */
    public List<Transaksi> getAllTransaksi(LocalDateTime startDate, LocalDateTime endDate) {
        List<Transaksi> list = new ArrayList<>();
        String sql = "SELECT t.*, " +
                     "k.nama as nama_kasir, " +
                     "c.nama as nama_customer " +
                     "FROM transaksi t " +
                     "LEFT JOIN users u ON t.id_user = u.id_user " +
                     "LEFT JOIN karyawan k ON u.id_karyawan = k.id_karyawan " +
                     "LEFT JOIN customer c ON t.id_customer = c.id_customer " +
                     "WHERE t.tanggal_transaksi BETWEEN ? AND ? " +
                     "ORDER BY t.tanggal_transaksi DESC";
        
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setTimestamp(1, Timestamp.valueOf(startDate));
            ps.setTimestamp(2, Timestamp.valueOf(endDate));
            
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                Transaksi t = new Transaksi();
                t.setIdTransaksi(rs.getInt("id_transaksi"));
                t.setKodeTransaksi(rs.getString("kode_transaksi"));
                t.setJenisTransaksi(rs.getString("jenis_transaksi"));
                t.setTotalHarga(rs.getBigDecimal("total_harga"));
                t.setStatusTransaksi(rs.getString("status_transaksi"));
                t.setTanggalTransaksi(rs.getTimestamp("tanggal_transaksi").toLocalDateTime());
                t.setNamaKasir(rs.getString("nama_kasir"));
                t.setNamaCustomer(rs.getString("nama_customer"));
                
                list.add(t);
            }
            
            rs.close();
            ps.close();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return list;
    }
}