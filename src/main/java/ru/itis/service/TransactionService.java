package ru.itis.service;

import ru.itis.model.Transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface TransactionService {

    Long addTransaction(Transaction transaction);

    List<Transaction> getUserTransactions(Long userId);

    List<Transaction> getRecentTransactions(Long userId, int limit);

    BigDecimal calculateAccountBalance(Long accountId);

    Map<String, BigDecimal> getCategorySpending(Long userId);

    Map<String, BigDecimal> getCategorySpending(Long userId, LocalDate start, LocalDate end);

    void deleteTransaction(Long transactionId);

    Transaction getTransaction(Long transactionId);

    boolean hasTransactionsWithCategory(Long categoryId);

    Long createTransaction(String accountIdStr, String categoryIdStr,
                           String amountStr, String description, Long userId);

    void deleteTransaction(String transactionIdStr, Long userId);

}
