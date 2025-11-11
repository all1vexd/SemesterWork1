package ru.itis.service.impl;

import jakarta.servlet.http.HttpServletRequest;
import org.eclipse.tags.shaded.org.apache.xpath.operations.Bool;
import ru.itis.model.Account;
import ru.itis.model.User;
import ru.itis.repository.AccountRepository;
import ru.itis.repository.TransactionRepository;
import ru.itis.repository.UserRepository;
import ru.itis.service.AccountService;
import ru.itis.service.TransactionService;
import ru.itis.service.UserService;

import java.math.BigDecimal;
import java.util.List;

public class AccountServiceImpl implements AccountService {

    private AccountRepository accountRepository;
    private TransactionService transactionService;
    private UserRepository userRepository;

    public AccountServiceImpl(AccountRepository accountRepository, UserRepository userRepository) {
        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
    }

    public void setTransactionService(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @Override
    public Long createAccount(Long ownerId, Account account) {
        Long id = accountRepository.save(account);

        accountRepository.addParticipant(id, ownerId);

        return id;
    }

    @Override
    public Account getAccount(Long accountId) {
        return accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
    }

    @Override
    public List<Account> getAccountsForUser(Long userId) {
        return accountRepository.findAccountsUserHasAccessTo(userId);
    }

    @Override
    public void updateAccountBalance(Long userId, Long accountId, BigDecimal newBalance) {
        if (!accountRepository.userHasAccess(userId, accountId)) {
            throw new SecurityException("Access denied");
        }

        accountRepository.updateInitialBalance(accountId, newBalance);
    }

    @Override
    public void addParticipant(Long ownerId, Long accountId, Long participantUserId) {
        if (!accountRepository.userHasAccess(ownerId, accountId)) {
            throw new SecurityException("You can't add participants to an account you don't own");
        }
        accountRepository.addParticipant(accountId, participantUserId);
    }

    @Override
    public void removeParticipant(Long ownerId, Long accountId, Long participantUserId) {
        if (!accountRepository.userHasAccess(ownerId, accountId)) {
            throw new SecurityException("Access denied");
        }
        accountRepository.removeParticipant(accountId, participantUserId);
    }

    @Override
    public void deleteAccount(Long userId, Long accountId) {
        if (!accountRepository.userHasAccess(userId, accountId)) {
            throw new SecurityException("Access denied");
        }

        accountRepository.delete(accountId);
    }

    @Override
    public BigDecimal calculateTotalBalance(List<Account> accounts) {
        return accounts.stream()
                .map(a -> transactionService.calculateAccountBalance(a.getId()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public Boolean userHasAccess(Long userId, Long accountId) {
        return accountRepository.userHasAccess(userId, accountId);
    }

    @Override
    public List<User> getParticipants(Long accountId, Long userId) {
        if (!accountRepository.userHasAccess(userId, accountId)) {
            throw new SecurityException("Нет доступа к счету");
        }
        return accountRepository.findParticipants(accountId);
    }

    @Override
    public void handleCreateAccount(String name, String currency, String balanceStr, Long userId) {

        BigDecimal balance = new BigDecimal(balanceStr);

        Account account = new Account(null, name, currency, balance, balance);

        createAccount(userId, account);

    }

    @Override
    public void handleUpdateBalance(String accountIdStr, String newBalanceStr, Long userId) {

        Long accountId = Long.valueOf(accountIdStr);
        BigDecimal newBalance = new BigDecimal(newBalanceStr);

        updateAccountBalance(userId, accountId, newBalance);
    }

    @Override
    public void handleDeleteAccount(String accountIdStr, Long userId) {
        Long accountId = Long.valueOf(accountIdStr);

        deleteAccount(userId, accountId);
    }

    @Override
    public void handleAddParticipant(String accountIdStr, String email, Long userId) {

        Long accountId = Long.valueOf(accountIdStr);

        User participant = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));

        addParticipant(userId, accountId, participant.getId());
    }

    @Override
    public void handleRemoveParticipant(String accountIdStr, String participantIdStr, Long userId) {
        Long accountId = Long.valueOf(accountIdStr);
        Long participantId = Long.valueOf(participantIdStr);

        removeParticipant(userId, accountId, participantId);
    }
}
