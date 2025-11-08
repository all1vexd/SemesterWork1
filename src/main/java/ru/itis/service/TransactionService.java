package ru.itis.service;

import ru.itis.model.Transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface TransactionService {

    Long addTransaction(Transaction transaction);

    List<Transaction> getUserTransactions(Long userId);

    BigDecimal calculateAccountBalance(Long accountId);

    Map<String, BigDecimal> getCategorySpending(Long userId, LocalDate start, LocalDate end);

}
