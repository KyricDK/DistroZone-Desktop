package models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Model untuk data kaos
 */
public class Kaos {
    private int idKaos;
    private String merekKaos;
    private String typeKaos;
    private String warnaKaos;
    private String size;
    private BigDecimal hargaJual;
    private BigDecimal hargaPokok;
    private int stokKaos;
    private String fotoKaos;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Constructor kosong
    public Kaos() {}
    
    // Getters and Setters
    public int getIdKaos() { return idKaos; }
    public void setIdKaos(int idKaos) { this.idKaos = idKaos; }
    
    public String getMerekKaos() { return merekKaos; }
    public void setMerekKaos(String merekKaos) { this.merekKaos = merekKaos; }
    
    public String getTypeKaos() { return typeKaos; }
    public void setTypeKaos(String typeKaos) { this.typeKaos = typeKaos; }
    
    public String getWarnaKaos() { return warnaKaos; }
    public void setWarnaKaos(String warnaKaos) { this.warnaKaos = warnaKaos; }
    
    public String getSize() { return size; }
    public void setSize(String size) { this.size = size; }
    
    public BigDecimal getHargaJual() { return hargaJual; }
    public void setHargaJual(BigDecimal hargaJual) { this.hargaJual = hargaJual; }
    
    public BigDecimal getHargaPokok() { return hargaPokok; }
    public void setHargaPokok(BigDecimal hargaPokok) { this.hargaPokok = hargaPokok; }
    
    public int getStokKaos() { return stokKaos; }
    public void setStokKaos(int stokKaos) { this.stokKaos = stokKaos; }
    
    public String getFotoKaos() { return fotoKaos; }
    public void setFotoKaos(String fotoKaos) { this.fotoKaos = fotoKaos; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}