package ru.itis.service;

import jakarta.servlet.http.HttpServletRequest;
import ru.itis.model.Account;
import ru.itis.model.User;

import java.math.BigDecimal;
import java.util.List;

public interface AccountService {

    Long createAccount(Long ownerId, Account account);

    Account getAccount(Long accountId);

    List<Account> getAccountsForUser(Long userId);

    void updateAccountBalance(Long userId, Long accountId, BigDecimal newBalance);

    void addParticipant(Long ownerId, Long accountId, Long userId);

    void removeParticipant(Long ownerId, Long accountId, Long userId);

    void deleteAccount(Long userId, Long accountId);

    BigDecimal calculateTotalBalance(List<Account> accounts);

    Boolean userHasAccess(Long userId, Long accountId);

    List<User> getParticipants(Long accountId, Long userId);


    public void handleCreateAccount(String name, String currency, String balanceStr, Long userId);
    public void handleUpdateBalance(String accountIdStr, String newBalanceStr, Long userId);
    public void handleDeleteAccount(String accountIdStr, Long userId);
    public void handleAddParticipant(String accountIdStr, String email, Long userId);
    public void handleRemoveParticipant(String accountIdStr, String participantIdStr, Long userId);

}
