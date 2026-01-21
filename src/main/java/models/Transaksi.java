package models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Model untuk header transaksi
 */
public class Transaksi {
    private int idTransaksi;
    private String kodeTransaksi;
    private Integer idUser;              // Kasir (offline)
    private Integer idCustomer;          // Customer (online)
    private String jenisTransaksi;       // offline / online
    private BigDecimal totalHarga;
    private String statusTransaksi;      // pending / verified / completed / cancelled
    private LocalDateTime tanggalTransaksi;
    private LocalDateTime createdAt;
    
    // Tambahan untuk join
    private String namaKasir;
    private String namaCustomer;
    
    // Constructor kosong
    public Transaksi() {}
    
    // Getters and Setters
    public int getIdTransaksi() { return idTransaksi; }
    public void setIdTransaksi(int idTransaksi) { this.idTransaksi = idTransaksi; }
    
    public String getKodeTransaksi() { return kodeTransaksi; }
    public void setKodeTransaksi(String kodeTransaksi) { this.kodeTransaksi = kodeTransaksi; }
    
    public Integer getIdUser() { return idUser; }
    public void setIdUser(Integer idUser) { this.idUser = idUser; }
    
    public Integer getIdCustomer() { return idCustomer; }
    public void setIdCustomer(Integer idCustomer) { this.idCustomer = idCustomer; }
    
    public String getJenisTransaksi() { return jenisTransaksi; }
    public void setJenisTransaksi(String jenisTransaksi) { this.jenisTransaksi = jenisTransaksi; }
    
    public BigDecimal getTotalHarga() { return totalHarga; }
    public void setTotalHarga(BigDecimal totalHarga) { this.totalHarga = totalHarga; }
    
    public String getStatusTransaksi() { return statusTransaksi; }
    public void setStatusTransaksi(String statusTransaksi) { this.statusTransaksi = statusTransaksi; }
    
    public LocalDateTime getTanggalTransaksi() { return tanggalTransaksi; }
    public void setTanggalTransaksi(LocalDateTime tanggalTransaksi) { this.tanggalTransaksi = tanggalTransaksi; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public String getNamaKasir() { return namaKasir; }
    public void setNamaKasir(String namaKasir) { this.namaKasir = namaKasir; }
    
    public String getNamaCustomer() { return namaCustomer; }
    public void setNamaCustomer(String namaCustomer) { this.namaCustomer = namaCustomer; }
    
    // Helper methods
    public boolean isOffline() {
        return "offline".equals(jenisTransaksi);
    }
    
    public boolean isOnline() {
        return "online".equals(jenisTransaksi);
    }
    
    public boolean isPending() {
        return "pending".equals(statusTransaksi);
    }
    
    public boolean isCompleted() {
        return "completed".equals(statusTransaksi);
    }
}