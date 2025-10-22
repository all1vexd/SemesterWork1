package ru.itis.repository.user;

import ru.itis.model.User;

import java.util.Optional;

public interface UserRepository {
    Long save(User user);
    Optional<User> findById(Long id);
    Optional<User> findByEmail(String email);
    void update(User user);
    void delete(Long id);
}
