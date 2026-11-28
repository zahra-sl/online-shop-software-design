package org.example.model;

public class Session {

    private final User user;
    private boolean active = true;

    public Session(User user) {
        this.user = Validation.requireNonNull(user, "User");
    }

    public boolean isActive() {
        return active;
    }

    public void end() {
        active = false;
    }

    public User requireUser() {
        if (!active) {
            throw new IllegalStateException("You must be logged in to do this");
        }
        return user;
    }

    public User requireCustomer() {
        return requireRole(UserRole.CUSTOMER, "Only customers can do this");
    }

    public User requireManager() {
        return requireRole(UserRole.MANAGER, "Only a manager can do this");
    }

    private User requireRole(UserRole role, String message) {
        User currentUser = requireUser();
        if (!currentUser.hasRole(role)) {
            throw new IllegalStateException(message);
        }
        return currentUser;
    }
}
