package utils;

import models.User;

/**
 * Session Manager untuk menyimpan user yang login
 * Menggunakan Singleton Pattern
 */
public class SessionManager {
    
    private static SessionManager instance;
    private User currentUser;
    
    private SessionManager() {}
    
    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }
    
    /**
     * Set user yang sedang login
     */
    public void setCurrentUser(User user) {
        this.currentUser = user;
    }
    
    /**
     * Dapatkan user yang sedang login
     */
    public User getCurrentUser() {
        return currentUser;
    }
    
    /**
     * Cek apakah ada user yang login
     */
    public boolean isLoggedIn() {
        return currentUser != null;
    }
    
    /**
     * Logout (hapus session)
     */
    public void logout() {
        currentUser = null;
    }
    
    /**
     * Cek apakah user adalah admin
     */
    public boolean isAdmin() {
        return currentUser != null && currentUser.isAdmin();
    }
    
    /**
     * Cek apakah user adalah kasir desktop
     */
    public boolean isKasirDesktop() {
        return currentUser != null && currentUser.isKasirDesktop();
    }
}