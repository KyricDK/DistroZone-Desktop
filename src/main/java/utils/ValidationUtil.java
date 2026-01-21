package utils;

import java.math.BigDecimal;
import java.util.regex.Pattern;

/**
 * Utility untuk validasi input
 */
public class ValidationUtil {
    
    // Pattern untuk validasi
    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");
    
    private static final Pattern PHONE_PATTERN = 
        Pattern.compile("^[0-9]{10,15}$");
    
    private static final Pattern NIK_PATTERN = 
        Pattern.compile("^[0-9]{16}$");
    
    /**
     * Validasi email
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email).matches();
    }
    
    /**
     * Validasi nomor telepon
     */
    public static boolean isValidPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return false;
        }
        // Hapus karakter non-digit
        String cleanPhone = phone.replaceAll("[^0-9]", "");
        return PHONE_PATTERN.matcher(cleanPhone).matches();
    }
    
    /**
     * Validasi NIK (16 digit)
     */
    public static boolean isValidNIK(String nik) {
        if (nik == null || nik.trim().isEmpty()) {
            return false;
        }
        return NIK_PATTERN.matcher(nik).matches();
    }
    
    /**
     * Validasi username (3-20 karakter, alfanumerik)
     */
    public static boolean isValidUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        return username.matches("^[a-zA-Z0-9_]{3,20}$");
    }
    
    /**
     * Validasi password (minimal 6 karakter)
     */
    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }
    
    /**
     * Validasi harga (harus positif)
     */
    public static boolean isValidPrice(BigDecimal price) {
        return price != null && price.compareTo(BigDecimal.ZERO) > 0;
    }
    
    /**
     * Validasi stok (harus >= 0)
     */
    public static boolean isValidStock(int stock) {
        return stock >= 0;
    }
    
    /**
     * Cek string kosong atau null
     */
    public static boolean isEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }
    
    /**
     * Cek string tidak kosong
     */
    public static boolean isNotEmpty(String str) {
        return !isEmpty(str);
    }
    
    /**
     * Validasi panjang string
     */
    public static boolean isValidLength(String str, int min, int max) {
        if (str == null) return false;
        int length = str.trim().length();
        return length >= min && length <= max;
    }
    
    /**
     * Sanitize string (hapus karakter berbahaya)
     */
    public static String sanitize(String input) {
        if (input == null) return "";
        return input.trim()
                   .replaceAll("<", "&lt;")
                   .replaceAll(">", "&gt;")
                   .replaceAll("\"", "&quot;")
                   .replaceAll("'", "&#x27;")
                   .replaceAll("/", "&#x2F;");
    }
}