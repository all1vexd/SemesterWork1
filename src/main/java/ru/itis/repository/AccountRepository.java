package ru.itis.repository;

import ru.itis.model.Account;
import ru.itis.model.User;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface AccountRepository {

    Long save(Account account);

    Optional<Account> findById(Long id);

    List<Account> findAccountsUserHasAccessTo(Long userId);

    void addParticipant(Long accountId, Long userId);

    void removeParticipant(Long accountId, Long userId);

    void updateInitialBalance(Long accountId, BigDecimal initialBalance);

    void delete(Long id);

    List<User> findParticipants(Long accountId);

    boolean userHasAccess(Long userId, Long accountId);

}
