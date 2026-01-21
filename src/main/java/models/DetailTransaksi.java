package models;

import java.math.BigDecimal;


public class DetailTransaksi {
    private int idDetail;
    private int idTransaksi;
    private int idKaos;
    private int jumlah;
    private BigDecimal hargaJualSaatIni;
    private BigDecimal hargaPokokSaatIni;
    private BigDecimal subtotal;
    
    // Tambahan untuk join dengan kaos
    private String merekKaos;
    private String warnaKaos;
    private String size;
    private String typeKaos;
    
    // Constructor kosong
    public DetailTransaksi() {}
    
    // Constructor dengan parameter
    public DetailTransaksi(int idTransaksi, int idKaos, int jumlah, 
                          BigDecimal hargaJualSaatIni, BigDecimal hargaPokokSaatIni) {
        this.idTransaksi = idTransaksi;
        this.idKaos = idKaos;
        this.jumlah = jumlah;
        this.hargaJualSaatIni = hargaJualSaatIni;
        this.hargaPokokSaatIni = hargaPokokSaatIni;
        this.subtotal = hargaJualSaatIni.multiply(BigDecimal.valueOf(jumlah));
    }
    
    // Getters and Setters
    public int getIdDetail() { return idDetail; }
    public void setIdDetail(int idDetail) { this.idDetail = idDetail; }
    
    public int getIdTransaksi() { return idTransaksi; }
    public void setIdTransaksi(int idTransaksi) { this.idTransaksi = idTransaksi; }
    
    public int getIdKaos() { return idKaos; }
    public void setIdKaos(int idKaos) { this.idKaos = idKaos; }
    
    public int getJumlah() { return jumlah; }
    public void setJumlah(int jumlah) { 
        this.jumlah = jumlah;
        // Auto calculate subtotal
        if (hargaJualSaatIni != null) {
            this.subtotal = hargaJualSaatIni.multiply(BigDecimal.valueOf(jumlah));
        }
    }
    
    public BigDecimal getHargaJualSaatIni() { return hargaJualSaatIni; }
    public void setHargaJualSaatIni(BigDecimal hargaJualSaatIni) { 
        this.hargaJualSaatIni = hargaJualSaatIni;
        // Auto calculate subtotal
        if (jumlah > 0) {
            this.subtotal = hargaJualSaatIni.multiply(BigDecimal.valueOf(jumlah));
        }
    }
    
    public BigDecimal getHargaPokokSaatIni() { return hargaPokokSaatIni; }
    public void setHargaPokokSaatIni(BigDecimal hargaPokokSaatIni) { 
        this.hargaPokokSaatIni = hargaPokokSaatIni;
    }
    
    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
    
    // Getters and Setters untuk join
    public String getMerekKaos() { return merekKaos; }
    public void setMerekKaos(String merekKaos) { this.merekKaos = merekKaos; }
    
    public String getWarnaKaos() { return warnaKaos; }
    public void setWarnaKaos(String warnaKaos) { this.warnaKaos = warnaKaos; }
    
    public String getSize() { return size; }
    public void setSize(String size) { this.size = size; }
    
    public String getTypeKaos() { return typeKaos; }
    public void setTypeKaos(String typeKaos) { this.typeKaos = typeKaos; }
    
   
    public BigDecimal getLabaBersih() {
        if (hargaJualSaatIni != null && hargaPokokSaatIni != null) {
            BigDecimal selisih = hargaJualSaatIni.subtract(hargaPokokSaatIni);
            return selisih.multiply(BigDecimal.valueOf(jumlah));
        }
        return BigDecimal.ZERO;
    }
}