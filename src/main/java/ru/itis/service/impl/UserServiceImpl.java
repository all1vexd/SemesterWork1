package ru.itis.service.impl;

import ru.itis.exceptions.AuthException;
import ru.itis.model.User;
import ru.itis.repository.SessionRepository;
import ru.itis.repository.UserRepository;
import ru.itis.service.UserService;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.UUID;

public class UserServiceImpl implements UserService {

    UserRepository userRepository;
    SessionRepository sessionRepository;

    public UserServiceImpl(UserRepository userRepository, SessionRepository sessionRepository) {
        this.userRepository = userRepository;
        this.sessionRepository = sessionRepository;
    }

    @Override
    public User getProfile(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new AuthException("User not found"));
    }

    @Override
    public void updateProfile(Long userId, String email, String fullName) {
        User oldUser = userRepository.findById(userId)
                .orElseThrow(() -> new AuthException("User not found"));
        oldUser.setEmail(email);
        oldUser.setFullName(fullName);
        userRepository.update(oldUser);
    }

    @Override
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User oldUser = userRepository.findById(userId)
                .orElseThrow(() -> new AuthException("User not found"));
        String salt = oldUser.getSalt();
        String saltedPassword = oldPassword + salt;
        String passwordHash = getPasswordHash(saltedPassword);

        if (!passwordHash.equals(oldUser.getPasswordHash())) {
            throw new AuthException("Current password is incorrect");
        }

        String newSalt = UUID.randomUUID().toString();
        String newSaltedPassword = newPassword + newSalt;
        String newPasswordHash = getPasswordHash(newSaltedPassword);

        oldUser.setPasswordHash(newPasswordHash);
        oldUser.setSalt(newSalt);
        userRepository.update(oldUser);

        sessionRepository.deleteAllSessions(userId);

    }

    @Override
    public void deleteAccount(Long userId) {
        userRepository.delete(userId);
    }

    private String getPasswordHash(String saltedPassword) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(saltedPassword.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}
