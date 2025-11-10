package ru.itis.service.impl;

import ru.itis.enums.CategoryType;
import ru.itis.model.Account;
import ru.itis.model.Category;
import ru.itis.model.Transaction;
import ru.itis.repository.AccountRepository;
import ru.itis.repository.CategoryRepository;
import ru.itis.repository.TransactionRepository;
import ru.itis.service.TransactionService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class TransactionServiceImpl implements TransactionService {

    TransactionRepository transactionRepository;
    AccountRepository accountRepository;
    CategoryRepository categoryRepository;

    public TransactionServiceImpl(TransactionRepository transactionRepository, AccountRepository accountRepository, CategoryRepository categoryRepository) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    public Long addTransaction(Transaction transaction) {

        accountRepository.findById(transaction.getAccountId())
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
        categoryRepository.findById(transaction.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));

        return transactionRepository.save(transaction);
    }

    @Override
    public List<Transaction> getUserTransactions(Long userId) {
        return transactionRepository.findByUserId(userId);
    }

    @Override
    public List<Transaction> getRecentTransactions(Long userId, int limit) {
        return transactionRepository.findByUserId(userId).stream()
                .sorted((t1, t2) -> t2.getTransactionDate().compareTo(t1.getTransactionDate()))
                .limit(limit)
                .collect(Collectors.toList());
    }

    @Override
    public BigDecimal calculateAccountBalance(Long accountId) {

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));

        List<Transaction> transactions = transactionRepository.findByAccountId(accountId);

        Set<Long> categoryIds = transactions.stream()
                .map(Transaction::getCategoryId)
                .collect(Collectors.toSet());

        Map<Long, Category> categories = categoryRepository.findByUserId(account.getUserId()).stream()
                .filter(category -> categoryIds.contains(category.getId()))
                .collect(Collectors.toMap(Category::getId, category -> category));

        BigDecimal balance = account.getInitialBalance();

        for (Transaction transaction : transactions) {
            Category category = categories.get(transaction.getCategoryId());
            if (category != null) {
                if (category.getType() == CategoryType.INCOME) {
                    balance = balance.add(transaction.getAmount());
                } else {
                    balance = balance.subtract(transaction.getAmount());
                }
            }
        }

        return balance;
    }

    @Override
    public Map<String, BigDecimal> getCategorySpending(Long userId) {
        return getCategorySpending(userId, LocalDate.now().withDayOfMonth(1), LocalDate.now());
    }

    @Override
    public Map<String, BigDecimal> getCategorySpending(Long userId, LocalDate start, LocalDate end) {
        LocalDateTime startTime = start.atStartOfDay();
        LocalDateTime endTime = end.atTime(23, 59, 59);

        List<Transaction> transactions = transactionRepository.findByUserId(userId).stream()
                .filter(transaction ->
                        !transaction.getTransactionDate().isBefore(startTime) &&
                        !transaction.getTransactionDate().isAfter(endTime))
                .collect(Collectors.toList());

        Map<Long, Category> categories = categoryRepository.findByUserId(userId).stream()
                .collect(Collectors.toMap(Category::getId, category -> category));

        Map<String, BigDecimal> categorySpending = new HashMap<>();

        for (Transaction transaction : transactions) {
            Category category = categories.get(transaction.getCategoryId());
            if (category != null) {
                String categoryName = category.getName();
                BigDecimal spending = transaction.getAmount();

                if (category.getType() == CategoryType.EXPENSE) {
                    spending = spending.negate();
                }

                categorySpending.merge(categoryName, spending, BigDecimal::add);
            }
        }
        return categorySpending;
    }

    @Override
    public void deleteTransaction(Long transactionId) {
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found"));

        transactionRepository.deleteById(transactionId);
    }

    @Override
    public Transaction getTransaction(Long transactionId) {
        return transactionRepository.findById(transactionId)
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found"));
    }

    @Override
    public boolean hasTransactionsWithCategory(Long categoryId) {
        List<Transaction> transactions = transactionRepository.findByCategoryId(categoryId);
        return !transactions.isEmpty();
    }
}
