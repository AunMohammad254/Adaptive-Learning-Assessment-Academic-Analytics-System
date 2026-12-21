package com.adaptivelearning.util;

import com.adaptivelearning.model.User;

/**
 * Tracks the currently logged-in user for the desktop session.
 */
public class SessionContext {
    private User currentUser;

    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public void clear() {
        this.currentUser = null;
    }
}
