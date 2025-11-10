package ru.itis.service;

import ru.itis.model.Account;

import java.math.BigDecimal;
import java.util.List;

public interface AccountService {

    Long createAccount(Account account);

    Account getAccount(Long accountId);

    List<Account> getUserAccounts(Long userId);

    void updateAccountBalance(Long accountId, BigDecimal newBalance);

    void addParticipant(Long accountId, Long userId);

    void removeParticipant(Long accountId, Long userId);

    void deleteAccount(Long accountId);

    BigDecimal calculateTotalBalance(List<Account> accounts);

}
