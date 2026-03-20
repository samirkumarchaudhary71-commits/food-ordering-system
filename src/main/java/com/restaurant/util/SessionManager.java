package com.restaurant.util;

import com.restaurant.model.User;

public class SessionManager {
    private static SessionManager instance;
    private User currentUser;

    private SessionManager() {}

    public static SessionManager getInstance() {
        if (instance == null) instance = new SessionManager();
        return instance;
    }

    public User getCurrentUser() { return currentUser; }
    public void setCurrentUser(User user) { this.currentUser = user; }

    public boolean isLoggedIn() { return currentUser != null; }
    public boolean isOwner() { return currentUser != null && "OWNER".equals(currentUser.getRole()); }
    public boolean isCustomer() { return currentUser != null && "CUSTOMER".equals(currentUser.getRole()); }
    public boolean isDelivery() { return currentUser != null && "DELIVERY".equals(currentUser.getRole()); }

    public void logout() { currentUser = null; }
}
