package ru.itis.service.impl;

import ru.itis.model.Account;
import ru.itis.repository.AccountRepository;
import ru.itis.repository.TransactionRepository;
import ru.itis.service.AccountService;
import ru.itis.service.TransactionService;

import java.math.BigDecimal;
import java.util.List;

public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final TransactionService transactionService;

    public AccountServiceImpl(AccountRepository accountRepository, TransactionService transactionService) {
        this.accountRepository = accountRepository;
        this.transactionService = transactionService;
    }

    @Override
    public Long createAccount(Account account) {
        return accountRepository.save(account);
    }

    @Override
    public Account getAccount(Long accountId) {
        return accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
    }

    @Override
    public List<Account> getUserAccounts(Long userId) {
        return accountRepository.findAccountsUserHasAccessTo(userId);
    }

    @Override
    public void updateAccountBalance(Long accountId, BigDecimal newBalance) {
        accountRepository.updateInitialBalance(accountId, newBalance);
    }

    @Override
    public void addParticipant(Long accountId, Long userId) {
        accountRepository.addParticipant(accountId, userId);
    }

    @Override
    public void removeParticipant(Long accountId, Long userId) {
        accountRepository.removeParticipant(accountId, userId);
    }

    @Override
    public void deleteAccount(Long accountId) {
        accountRepository.delete(accountId);
    }

    @Override
    public BigDecimal calculateTotalBalance(List<Account> accounts) {
        return accounts.stream()
                .map(a -> transactionService.calculateAccountBalance(a.getId()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
