package ru.itis.service.impl;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.itis.enums.CategoryType;
import ru.itis.model.Account;
import ru.itis.model.Category;
import ru.itis.model.Transaction;
import ru.itis.model.User;
import ru.itis.repository.AccountRepository;
import ru.itis.repository.CategoryRepository;
import ru.itis.repository.TransactionRepository;
import ru.itis.service.AccountService;
import ru.itis.service.CategoryService;
import ru.itis.service.TransactionService;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class TransactionServiceImpl implements TransactionService {

    private TransactionRepository transactionRepository;
    private AccountRepository accountRepository;
    private CategoryRepository categoryRepository;
    private AccountService accountService;
    private CategoryService categoryService;

    public TransactionServiceImpl(TransactionRepository transactionRepository, AccountRepository accountRepository, CategoryRepository categoryRepository) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
        this.categoryRepository = categoryRepository;
    }

    public void setAccountService(AccountService accountService) {
        this.accountService = accountService;
    }

    public void setCategoryService(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @Override
    public Long addTransaction(Transaction transaction) {

        accountRepository.findById(transaction.getAccountId())
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
        categoryRepository.findById(transaction.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));
        if (!accountRepository.userHasAccess(transaction.getUserId(), transaction.getAccountId())) {
            throw new SecurityException("User does not have access to account");
        }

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

        Set<Long> userIds = transactions.stream()
                .map(Transaction::getUserId)
                .collect(Collectors.toSet());

        Map<Long, Category> categories = new HashMap<>();

        for (Long userId : userIds) {
            categoryRepository.findByUserId(userId).forEach(c -> categories.put(c.getId(), c));
        }

        BigDecimal balance = account.getInitialBalance() != null
                ? account.getInitialBalance()
                : BigDecimal.ZERO;

        for (Transaction transaction : transactions) {
            Category category = categories.get(transaction.getCategoryId());
            if (category == null) continue;

            if (category.getType() == CategoryType.INCOME) {
                balance = balance.add(transaction.getAmount());
            } else {
                balance = balance.subtract(transaction.getAmount());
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

        if (!accountRepository.userHasAccess(transaction.getUserId(), transaction.getAccountId())) {
            throw new SecurityException("No access");
        }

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

    @Override
    public Long createTransaction(String accountIdStr, String categoryIdStr, String amountStr, String description, Long userId) {

        if (accountIdStr == null || categoryIdStr == null || amountStr == null) {
            throw new IllegalArgumentException("Не все обязательные поля заполнены");
        }

        Long accountId, categoryId;
        BigDecimal amount;

        try {
            accountId = Long.parseLong(accountIdStr);
            categoryId = Long.parseLong(categoryIdStr);
            amount = new BigDecimal(amountStr);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Некорректный формат числовых значений");
        }

        if (!accountService.userHasAccess(userId, accountId)) {
            throw new SecurityException("У вас нет доступа к этому счету");
        }

        Category category = categoryService.getCategory(categoryId);
        if (!category.getUserId().equals(userId)) {
            throw new SecurityException("У вас нет доступа к этой категории");
        }

        if (category.getType() == CategoryType.EXPENSE) {
            BigDecimal currentBalance = calculateAccountBalance(accountId);
            if (currentBalance.compareTo(amount) < 0) {
                throw new IllegalArgumentException("Недостаточно средств на счете для выполнения операции");
            }
        }

        Transaction transaction = new Transaction();
        transaction.setUserId(userId);
        transaction.setAccountId(accountId);
        transaction.setCategoryId(categoryId);
        transaction.setAmount(amount);
        transaction.setTransactionDate(LocalDateTime.now());

        Long transactionId = addTransaction(transaction);

        return transactionId;
    }

    @Override
    public void deleteTransaction(String transactionIdStr, Long userId) {
        if (transactionIdStr == null) {
            throw new IllegalArgumentException("ID транзакции не указан");
        }

        Long transactionId;
        try {
            transactionId = Long.parseLong(transactionIdStr);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Некорректный ID транзакции");
        }

        Transaction transaction = getTransaction(transactionId);
        if (!transaction.getUserId().equals(userId)) {
            throw new SecurityException("У вас нет доступа к этой транзакции");
        }

        deleteTransaction(transactionId);
    }
}
