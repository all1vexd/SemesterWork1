package ru.itis.service.impl;

import ru.itis.exceptions.AuthException;
import ru.itis.model.Session;
import ru.itis.model.User;
import ru.itis.repository.SessionRepository;
import ru.itis.repository.UserRepository;
import ru.itis.service.SecurityService;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Properties;
import java.util.UUID;

public class SecurityServiceImpl implements SecurityService {

    private final UserRepository userRepository;
    private final SessionRepository sessionRepository;
    private final Base64.Encoder base64Encoder;
    private final Duration sessionDuration;
    private final Properties properties;

    public SecurityServiceImpl(UserRepository userRepository, SessionRepository sessionRepository, Properties properties) {
        this.userRepository = userRepository;
        this.sessionRepository = sessionRepository;
        this.base64Encoder = Base64.getEncoder();
        this.properties = properties;

        Duration currentDuration;
        String duration = properties.getProperty("session.duration.minutes", "5");

        try {
            long minutes =Long.parseLong(duration);
            currentDuration = Duration.ofMinutes(minutes);
        } catch (NumberFormatException e) {
            System.err.println("Invalid session duration value in properties. Defaulting to 5 minutes.");
            currentDuration = Duration.ofMinutes(5);
        }
        this.sessionDuration = currentDuration;
    }

    @Override
    public String registerUser(String email, String password, String passwordRepeat, String fullName) {
        if (!password.equals(passwordRepeat)) {
            throw new AuthException("Passwords don't match");
        }
        if (userRepository.findByEmail(email).isPresent()) {
            throw new AuthException("User with this email already exists");
        }

        String salt = UUID.randomUUID().toString();
        String saltedPassword = password + salt;
        String passwordHash = getPasswordHash(saltedPassword);
        User user = new User(null, fullName, email, passwordHash, salt, LocalDateTime.now());

        Long userId = userRepository.save(user);

        String sessionId = UUID.randomUUID().toString();
        sessionRepository.addSession(userId, sessionId, LocalDateTime.now().plus(sessionDuration));
        return sessionId;
    }

    @Override
    public String loginUser(String email, String password) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new AuthException("Email not found"));
        String salt = user.getSalt();
        String saltedPassword = password + salt;
        String passwordHash = getPasswordHash(saltedPassword);
        if (!passwordHash.equals(user.getPasswordHash())) {
            throw new AuthException("Invalid password");
        }
        String sessionId = UUID.randomUUID().toString();
        sessionRepository.addSession(user.getId(), sessionId, LocalDateTime.now().plus(sessionDuration));
        return sessionId;
    }

    @Override
    public User getUser(String sessionId) {
        Session session = sessionRepository.getSessionById(sessionId).orElseThrow(() -> new AuthException("Session not found"));
        if (session.getExpireAt().isBefore(LocalDateTime.now())) {
            throw new AuthException("Expired session");
        }
        return userRepository.findById(session.getUserId()).orElseThrow(() -> new AuthException("User not found"));
    }

    private String getPasswordHash(String saltedPassword) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(saltedPassword.getBytes(StandardCharsets.UTF_8));
            return base64Encoder.encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

}
