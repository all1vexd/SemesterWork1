package ru.itis.repository;

import ru.itis.model.Transaction;

import java.util.List;
import java.util.Optional;

public interface TransactionRepository {

    Long save(Transaction transaction);

    Optional<Transaction> findById(Long id);

    List<Transaction> findByUserId(Long userId);

    List<Transaction> findByAccountId(Long accountId);

    List<Transaction> findByCategoryId(Long categoryId);

    void deleteById(Long id);

    void update(Transaction transaction);
}
