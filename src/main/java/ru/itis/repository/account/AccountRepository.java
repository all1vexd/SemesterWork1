package ru.itis.repository.account;

import ru.itis.model.Account;

import java.util.List;
import java.util.Optional;

public interface AccountRepository {
    Long save(Account account, Long userId);
    Optional<Account> findById(Long id, Long userId);
    List<Account> findAllByUserId(Long userId);
    void update(Account account, Long userId);
    void delete(Long id, Long userId);
}
