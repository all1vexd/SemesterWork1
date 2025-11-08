package ru.itis.repository;

import ru.itis.model.Session;
import ru.itis.model.User;

import java.time.LocalDateTime;
import java.util.Optional;

public interface SessionRepository {

    void addSession(Long userId, String sessionId, LocalDateTime expireAt);

    Optional<Session> getSessionById(String sessionId);

    void delete(String sessionId);

    void deleteAllSessions(Long userId);
}
