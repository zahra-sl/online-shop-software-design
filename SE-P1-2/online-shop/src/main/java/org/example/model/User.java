package org.example.model;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public class User {

    private final long id;
    private String fullName;
    private ContactInfo contactInfo;
    private PasswordHash passwordHash;
    private final UserRole role;
    private final LocalDateTime createdAt;
    private final Map<Long, Address> addresses = new LinkedHashMap<>();
    private Long defaultAddressId;
    private long nextAddressId = 1;

    public User(
            long id,
            String fullName,
            ContactInfo contactInfo,
            PasswordHash passwordHash,
            UserRole role) {
        this.id = id;
        this.passwordHash = Validation.requireNonNull(passwordHash, "Password");
        this.role = Validation.requireNonNull(role, "Role");
        this.createdAt = LocalDateTime.now();
        updateProfile(fullName, contactInfo);
    }

    public long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getPublicName() {
        return fullName.split("\\s+")[0];
    }

    public ContactInfo getContactInfo() {
        return contactInfo;
    }

    public UserRole getRole() {
        return role;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public boolean hasRole(UserRole expectedRole) {
        return role == expectedRole;
    }

    public boolean passwordMatches(String plainText) {
        return passwordHash.matches(plainText);
    }

    public void changePassword(PasswordHash newPasswordHash) {
        passwordHash = Validation.requireNonNull(newPasswordHash, "Password");
    }

    public final void updateProfile(String newFullName, ContactInfo newContactInfo) {
        String validatedName = Validation.requireNonBlank(newFullName, "Full name");
        contactInfo = Validation.requireNonNull(newContactInfo, "Contact info");
        fullName = validatedName;
    }

    public long addAddress(Address address) {
        Validation.requireNonNull(address, "Address");
        long addressId = nextAddressId++;
        addresses.put(addressId, address);
        if (defaultAddressId == null) {
            defaultAddressId = addressId;
        }
        return addressId;
    }

    public void replaceAddress(long addressId, Address address) {
        requireAddressExists(addressId);
        addresses.put(addressId, Validation.requireNonNull(address, "Address"));
    }

    public void removeAddress(long addressId) {
        requireAddressExists(addressId);
        addresses.remove(addressId);
        if (isDefaultAddress(addressId)) {
            defaultAddressId = addresses.keySet().stream().findFirst().orElse(null);
        }
    }

    public void setDefaultAddress(long addressId) {
        requireAddressExists(addressId);
        defaultAddressId = addressId;
    }

    public Address getAddress(long addressId) {
        requireAddressExists(addressId);
        return addresses.get(addressId);
    }

    public Map<Long, Address> getAddresses() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(addresses));
    }

    public boolean isDefaultAddress(long addressId) {
        return defaultAddressId != null && defaultAddressId == addressId;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof User user && id == user.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    private void requireAddressExists(long addressId) {
        if (!addresses.containsKey(addressId)) {
            throw new IllegalArgumentException("You have no address with id " + addressId);
        }
    }
}
