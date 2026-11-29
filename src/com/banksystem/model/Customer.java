
package com.banksystem.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class Customer {

    // Fields
    private Long customerId;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String address;
    private LocalDateTime createdAt;


    // Constructor for new customers
    public Customer(String firstName, String lastName,
                    String email, String phone, String address) {

        setFirstName(firstName);
        setLastName(lastName);
        setEmail(email);
        setPhone(phone);
        setAddress(address);

        this.createdAt = LocalDateTime.now();
    }


    // Constructor for database mapping
    public Customer(Long customerId, String firstName,
                    String lastName, String email,
                    String phone, String address,
                    LocalDateTime createdAt) {

        if (customerId == null || customerId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid customer ID.");
        }

        this.customerId = customerId;

        setFirstName(firstName);
        setLastName(lastName);
        setEmail(email);
        setPhone(phone);
        setAddress(address);

        if (createdAt == null
                || createdAt.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Invalid customer creation date.");
        }

        this.createdAt = createdAt;
    }


    // Getters
    public Long getCustomerId() {
        return customerId;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getAddress() {
        return address;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }


    // Setters
    public void setFirstName(String firstName) {
        validateName(firstName, "First name");
        this.firstName = firstName.trim();
    }

    public void setLastName(String lastName) {
        validateName(lastName, "Last name");
        this.lastName = lastName.trim();
    }

    public void setEmail(String email) {

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "Email cannot be empty.");
        }

        String trimmedEmail = email.trim();

        int atIndex = trimmedEmail.indexOf("@");
        int dotIndex = trimmedEmail.lastIndexOf(".");

        if (trimmedEmail.length() > 100
                || atIndex <= 0
                || dotIndex <= atIndex + 1
                || dotIndex == trimmedEmail.length() - 1
                || trimmedEmail.contains(" ")) {

            throw new IllegalArgumentException(
                    "Invalid email address.");
        }

        this.email = trimmedEmail.toLowerCase();
    }

    public void setPhone(String phone) {

        if (phone == null || phone.isBlank()) {
            throw new IllegalArgumentException(
                    "Phone cannot be empty.");
        }

        String trimmedPhone = phone.trim();

        if (trimmedPhone.length() > 20) {
            throw new IllegalArgumentException(
                    "Phone cannot exceed 20 characters.");
        }

        int startIndex = 0;

        if (trimmedPhone.charAt(0) == '+') {
            startIndex = 1;
        }

        if (startIndex == trimmedPhone.length()) {
            throw new IllegalArgumentException(
                    "Phone must contain digits.");
        }

        for (int i = startIndex; i < trimmedPhone.length(); i++) {

            if (!Character.isDigit(trimmedPhone.charAt(i))) {
                throw new IllegalArgumentException(
                        "Phone must contain only digits and an optional leading plus sign.");
            }
        }

        this.phone = trimmedPhone;
    }

    public void setAddress(String address) {

        if (address != null && address.trim().length() > 255) {
            throw new IllegalArgumentException(
                    "Address cannot exceed 255 characters.");
        }

        this.address = address == null || address.isBlank()
                ? null : address.trim();
    }


    // Validation Methods
    private void validateName(String name, String fieldName) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + " cannot be empty.");
        }

        String trimmedName = name.trim();

        if (trimmedName.length() < 2
                || trimmedName.length() > 50) {

            throw new IllegalArgumentException(
                    fieldName + " must be between 2 and 50 characters.");
        }
    }


    // Business Methods
    public String getFullName() {
        return firstName + " " + lastName;
    }


    // Object Methods
    @Override
    public String toString() {

        return "Customer{" +
                "customerId=" + customerId +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", fullName='" + getFullName() + '\'' +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                ", address='" + address + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }

    @Override
    public boolean equals(Object obj) {

        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Customer)) {
            return false;
        }

        Customer customer = (Customer) obj;

        return customerId != null
                && customerId.equals(customer.customerId);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(customerId);
    }
}
