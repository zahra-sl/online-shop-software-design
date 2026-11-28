package org.example.service;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import org.example.model.Address;
import org.example.model.ContactInfo;
import org.example.model.PasswordHash;
import org.example.model.RecoveryLink;
import org.example.model.Session;
import org.example.model.User;
import org.example.model.UserRole;
import org.example.model.Validation;

public class UserService {

    private static final long NO_USER = 0;

    private final Map<Long, User> users = new LinkedHashMap<>();
    private final Map<String, RecoveryLink> recoveryLinks = new HashMap<>();
    private long nextUserId = 1;

    public User registerCustomer(String fullName, ContactInfo contactInfo, String password) {
        return createUser(fullName, contactInfo, password, UserRole.CUSTOMER);
    }

    public User createManager(String fullName, ContactInfo contactInfo, String password) {
        return createUser(fullName, contactInfo, password, UserRole.MANAGER);
    }

    public Session login(String identifier, String password) {
        Validation.requireNonBlank(identifier, "Email or phone number");
        Validation.requireNonBlank(password, "Password");
        User user = findByIdentifier(identifier)
                .filter(candidate -> candidate.passwordMatches(password))
                .orElseThrow(() -> new IllegalArgumentException(
                        "Email/phone number or password is wrong"));
        return new Session(user);
    }

    public void logout(Session session) {
        session.end();
    }

    public RecoveryLink requestPasswordRecovery(String identifier) {
        Validation.requireNonBlank(identifier, "Email or phone number");
        User user = findByIdentifier(identifier)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No account is registered with " + identifier));
        RecoveryLink link = RecoveryLink.issueFor(user.getId());
        recoveryLinks.put(link.token(), link);
        return link;
    }

    public void resetPassword(String token, String newPassword) {
        RecoveryLink link = recoveryLinks.get(token);
        if (link == null) {
            throw new IllegalArgumentException("This recovery link is not valid");
        }
        users.get(link.userId()).changePassword(PasswordHash.fromPlainText(newPassword));
        recoveryLinks.remove(token);
    }

    public User getProfile(Session session) {
        return session.requireUser();
    }

    public void updateProfile(Session session, String fullName, ContactInfo contactInfo) {
        User user = session.requireUser();
        Validation.requireNonNull(contactInfo, "Contact info");
        ensureContactAvailable(contactInfo, user.getId());
        user.updateProfile(fullName, contactInfo);
    }

    public long addAddress(Session session, Address address) {
        return session.requireUser().addAddress(address);
    }

    public void updateAddress(Session session, long addressId, Address address) {
        session.requireUser().replaceAddress(addressId, address);
    }

    public void removeAddress(Session session, long addressId) {
        session.requireUser().removeAddress(addressId);
    }

    public void setDefaultAddress(Session session, long addressId) {
        session.requireUser().setDefaultAddress(addressId);
    }

    public Map<Long, Address> getAddresses(Session session) {
        return session.requireUser().getAddresses();
    }

    private User createUser(
            String fullName, ContactInfo contactInfo, String password, UserRole role) {
        Validation.requireNonNull(contactInfo, "Contact info");
        ensureContactAvailable(contactInfo, NO_USER);
        User user = new User(
                nextUserId, fullName, contactInfo, PasswordHash.fromPlainText(password), role);
        users.put(nextUserId, user);
        nextUserId++;
        return user;
    }

    private void ensureContactAvailable(ContactInfo contactInfo, long ignoredUserId) {
        boolean taken = users.values().stream()
                .filter(user -> user.getId() != ignoredUserId)
                .anyMatch(user -> user.getContactInfo().overlapsWith(contactInfo));
        if (taken) {
            throw new IllegalArgumentException("This email or phone number is already registered");
        }
    }

    private Optional<User> findByIdentifier(String identifier) {
        return users.values().stream()
                .filter(user -> user.getContactInfo().matches(identifier))
                .findFirst();
    }
}
