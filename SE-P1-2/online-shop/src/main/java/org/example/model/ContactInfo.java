package org.example.model;

import java.util.Locale;

public record ContactInfo(Email email, PhoneNumber phoneNumber) {

    public ContactInfo {
        if (email == null && phoneNumber == null) {
            throw new IllegalArgumentException("Email or phone number is required");
        }
    }

    public static ContactInfo of(String emailText, String phoneText) {
        Email email = isAbsent(emailText) ? null : new Email(emailText);
        PhoneNumber phoneNumber = isAbsent(phoneText) ? null : new PhoneNumber(phoneText);
        return new ContactInfo(email, phoneNumber);
    }

    public boolean matches(String identifier) {
        String normalized = identifier.trim();
        boolean matchesEmail = email != null
                && email.value().equals(normalized.toLowerCase(Locale.ROOT));
        boolean matchesPhone = phoneNumber != null && phoneNumber.value().equals(normalized);
        return matchesEmail || matchesPhone;
    }

    public boolean overlapsWith(ContactInfo other) {
        boolean sameEmail = email != null && email.equals(other.email);
        boolean samePhone = phoneNumber != null && phoneNumber.equals(other.phoneNumber);
        return sameEmail || samePhone;
    }

    public String describe() {
        String emailText = email == null ? "-" : email.value();
        String phoneText = phoneNumber == null ? "-" : phoneNumber.value();
        return "email: " + emailText + ", phone: " + phoneText;
    }

    private static boolean isAbsent(String text) {
        return text == null || text.isBlank();
    }
}
