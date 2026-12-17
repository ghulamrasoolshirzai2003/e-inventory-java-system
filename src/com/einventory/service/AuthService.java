package com.einventory.service;

import com.einventory.model.Role;
import com.einventory.model.User;
import com.einventory.repository.DataStore;
import com.einventory.util.PasswordUtil;
import com.einventory.util.ValidationUtil;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Handles user authentication, registration, session management, and admin user administration.
 */
public class AuthService {
    private final DataStore store;
    private User currentUser;

    public AuthService(DataStore store) {
        this.store = store;
    }

    /**
     * Authenticates a user by username or email and password.
     *
     * @param identifier username or email address
     * @param password   plaintext password
     * @return authenticated User
     * @throws IllegalArgumentException if credentials are invalid or account is disabled
     */
    public User login(String identifier, String password) {
        if (!ValidationUtil.isNonBlank(identifier) || !ValidationUtil.isNonBlank(password)) {
            throw new IllegalArgumentException("Please enter both your username/email and password.");
        }
        String needle = identifier.trim().toLowerCase();
        Optional<User> match = store.getUsers().stream()
                .filter(u -> u.getUsername().equalsIgnoreCase(needle) || u.getEmail().equalsIgnoreCase(needle))
                .findFirst();

        if (match.isEmpty()) {
            throw new IllegalArgumentException("Invalid username/email or password.");
        }

        User user = match.get();
        if (!PasswordUtil.verifyPassword(password, user.getPasswordSalt(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid username/email or password.");
        }
        if (!user.isActive()) {
            throw new IllegalArgumentException("This account has been deactivated. Contact an administrator.");
        }

        this.currentUser = user;
        return user;
    }

    /**
     * Ends the current user session.
     */
    public void logout() {
        this.currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isAuthenticated() {
        return currentUser != null;
    }

    public boolean isAdmin() {
        return currentUser != null && currentUser.getRole() == Role.ADMIN;
    }

    /**
     * Registers a new Normal User account from the login screen.
     */
    public User registerCustomer(String fullName, String username, String email, String password) {
        return createUser(fullName, username, email, password, Role.USER, true);
    }

    /**
     * Creates a user account (used for both self-registration and admin user creation).
     */
    public User createUser(String fullName, String username, String email,
                           String password, Role role, boolean active) {
        if (!ValidationUtil.isNonBlank(fullName)) {
            throw new IllegalArgumentException("Full name is required.");
        }
        if (!ValidationUtil.isValidUsername(username)) {
            throw new IllegalArgumentException("Username must be 3-24 characters (letters, numbers, ., _, -).");
        }
        if (!ValidationUtil.isValidEmail(email)) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters long.");
        }

        String trimmedUsername = username.trim();
        String trimmedEmail = email.trim();
        for (User existing : store.getUsers()) {
            if (existing.getUsername().equalsIgnoreCase(trimmedUsername)) {
                throw new IllegalArgumentException("Username '" + trimmedUsername + "' is already taken.");
            }
            if (existing.getEmail().equalsIgnoreCase(trimmedEmail)) {
                throw new IllegalArgumentException("An account with email '" + trimmedEmail + "' already exists.");
            }
        }

        String salt = PasswordUtil.generateSalt();
        String hash = PasswordUtil.hashPassword(password, salt);
        User user = new User(store.nextUserId(), fullName.trim(), trimmedUsername,
                trimmedEmail, salt, hash, role, active, LocalDateTime.now());
        store.getUsers().add(user);
        store.saveUsers();
        return user;
    }

    public List<User> getAllUsers() {
        return new ArrayList<>(store.getUsers());
    }

    public void updateUserRoleAndStatus(String userId, Role newRole, boolean active) {
        User target = store.findUserById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
        if (currentUser != null && target.getId().equals(currentUser.getId())) {
            if (!active) {
                throw new IllegalArgumentException("You cannot deactivate your own active session.");
            }
            if (newRole != Role.ADMIN) {
                throw new IllegalArgumentException("You cannot remove your own Administrator role.");
            }
        }
        target.setRole(newRole);
        target.setActive(active);
        store.saveUsers();
    }

    public void resetUserPassword(String userId, String newPassword) {
        if (newPassword == null || newPassword.length() < 6) {
            throw new IllegalArgumentException("New password must be at least 6 characters long.");
        }
        User target = store.findUserById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
        String salt = PasswordUtil.generateSalt();
        target.setPasswordSalt(salt);
        target.setPasswordHash(PasswordUtil.hashPassword(newPassword, salt));
        store.saveUsers();
    }

    public void deleteUser(String userId) {
        User target = store.findUserById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
        if (currentUser != null && target.getId().equals(currentUser.getId())) {
            throw new IllegalArgumentException("You cannot delete the currently signed-in account.");
        }
        store.getUsers().remove(target);
        store.saveUsers();
    }
}
