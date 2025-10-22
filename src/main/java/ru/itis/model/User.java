package ru.itis.model;

import java.time.LocalDate;

public class User {
    private Long id;
    private String fullName;
    private String email;
    private String passwordHash;
    private String salt;
    private LocalDate registrationDate;

    public User(Long id, String fullName, String email, String passwordHash, String salt, LocalDate registrationDate) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.passwordHash = passwordHash;
        this.salt = salt;
        this.registrationDate = registrationDate;
    }

    public User(String fullName, String email, String passwordHash, String salt, LocalDate registrationDate) {
        this(null, fullName, email, passwordHash, salt, registrationDate);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getSalt() {
        return salt;
    }

    public void setSalt(String salt) {
        this.salt = salt;
    }

    public LocalDate getRegistrationDate() {
        return registrationDate;
    }

    public void setRegistrationDate(LocalDate registrationDate) {
        this.registrationDate = registrationDate;
    }
}
