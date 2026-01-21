package models;

import java.time.LocalDateTime;

/**
 * Model untuk data karyawan
 */
public class Karyawan {
    private int idKaryawan;
    private String nama;
    private String alamat;
    private String noTelepon;
    private String nik;
    private String fotoKaryawan;
    private LocalDateTime createdAt;
    
    // Constructor kosong
    public Karyawan() {}
    
    // Constructor lengkap
    public Karyawan(int idKaryawan, String nama, String alamat, String noTelepon, 
                    String nik, String fotoKaryawan, LocalDateTime createdAt) {
        this.idKaryawan = idKaryawan;
        this.nama = nama;
        this.alamat = alamat;
        this.noTelepon = noTelepon;
        this.nik = nik;
        this.fotoKaryawan = fotoKaryawan;
        this.createdAt = createdAt;
    }
    
    // Getters and Setters
    public int getIdKaryawan() { return idKaryawan; }
    public void setIdKaryawan(int idKaryawan) { this.idKaryawan = idKaryawan; }
    
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    
    public String getAlamat() { return alamat; }
    public void setAlamat(String alamat) { this.alamat = alamat; }
    
    public String getNoTelepon() { return noTelepon; }
    public void setNoTelepon(String noTelepon) { this.noTelepon = noTelepon; }
    
    public String getNik() { return nik; }
    public void setNik(String nik) { this.nik = nik; }
    
    public String getFotoKaryawan() { return fotoKaryawan; }
    public void setFotoKaryawan(String fotoKaryawan) { this.fotoKaryawan = fotoKaryawan; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}