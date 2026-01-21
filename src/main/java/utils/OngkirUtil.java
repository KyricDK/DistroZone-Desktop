package utils;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;


public class OngkirUtil {
    
    // Map tarif ongkir per wilayah (per kg)
    private static final Map<String, BigDecimal> TARIF_ONGKIR = new HashMap<>();
    
    static {
        TARIF_ONGKIR.put("Jakarta", new BigDecimal("24000"));
        TARIF_ONGKIR.put("Depok", new BigDecimal("24000"));
        TARIF_ONGKIR.put("Bekasi", new BigDecimal("25000"));
        TARIF_ONGKIR.put("Tangerang", new BigDecimal("25000"));
        TARIF_ONGKIR.put("Bogor", new BigDecimal("27000"));
        TARIF_ONGKIR.put("Jawa Barat", new BigDecimal("31000"));
        TARIF_ONGKIR.put("Jawa Tengah", new BigDecimal("39000"));
        TARIF_ONGKIR.put("Jawa Timur", new BigDecimal("47000"));
    }
    
    public static int hitungBeratKg(int jumlahKaos) {
        if (jumlahKaos <= 0) {
            return 0;
        }
        // Pembulatan ke atas: (jumlahKaos + 2) / 3
        return (jumlahKaos + 2) / 3;
    }
    
   
    public static BigDecimal hitungOngkir(String wilayah, int jumlahKaos) {
        // Cek wilayah valid
        if (!TARIF_ONGKIR.containsKey(wilayah)) {
            throw new IllegalArgumentException("Wilayah tidak tersedia: " + wilayah);
        }
        
        // Hitung berat
        int beratKg = hitungBeratKg(jumlahKaos);
        
        // Hitung ongkir
        BigDecimal tarifPerKg = TARIF_ONGKIR.get(wilayah);
        return tarifPerKg.multiply(BigDecimal.valueOf(beratKg));
    }
    
    public static BigDecimal getTarifPerKg(String wilayah) {
        return TARIF_ONGKIR.getOrDefault(wilayah, BigDecimal.ZERO);
    }
    
    
    public static boolean isWilayahTersedia(String wilayah) {
        return TARIF_ONGKIR.containsKey(wilayah);
    }
    
  
    public static String[] getWilayahTersedia() {
        return TARIF_ONGKIR.keySet().toArray(new String[0]);
    }
    
    public static Map<String, BigDecimal> getAllTarif() {
        return new HashMap<>(TARIF_ONGKIR);
    }
}