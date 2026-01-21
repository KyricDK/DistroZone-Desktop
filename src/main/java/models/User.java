package models;

/**
 * Model User untuk menyimpan data user yang login
 */
public class User {
    private int idUser;
    private int idKaryawan;
    private String username;
    private String role;
    private String namaKaryawan;
    private String noTelepon;
    private String fotoKaryawan;
    
    // Constructor kosong
    public User() {}
    
    // Constructor dengan parameter
    public User(int idUser, int idKaryawan, String username, String role, 
                String namaKaryawan, String noTelepon, String fotoKaryawan) {
        this.idUser = idUser;
        this.idKaryawan = idKaryawan;
        this.username = username;
        this.role = role;
        this.namaKaryawan = namaKaryawan;
        this.noTelepon = noTelepon;
        this.fotoKaryawan = fotoKaryawan;
    }
    
    // Getters and Setters
    public int getIdUser() { return idUser; }
    public void setIdUser(int idUser) { this.idUser = idUser; }
    
    public int getIdKaryawan() { return idKaryawan; }
    public void setIdKaryawan(int idKaryawan) { this.idKaryawan = idKaryawan; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    
    public String getNamaKaryawan() { return namaKaryawan; }
    public void setNamaKaryawan(String namaKaryawan) { this.namaKaryawan = namaKaryawan; }
    
    public String getNoTelepon() { return noTelepon; }
    public void setNoTelepon(String noTelepon) { this.noTelepon = noTelepon; }
    
    public String getFotoKaryawan() { return fotoKaryawan; }
    public void setFotoKaryawan(String fotoKaryawan) { this.fotoKaryawan = fotoKaryawan; }
    
    // Helper methods
    public boolean isAdmin() {
        return "admin".equals(role);
    }
    
    public boolean isKasirDesktop() {
        return "kasir_desktop".equals(role);
    }
    
    public boolean isKasirWeb() {
        return "kasir_web".equals(role);
    }
}