package ru.itis.repository;

import ru.itis.model.Budget;

import java.util.List;
import java.util.Optional;

public interface BudgetRepository {

    Long save(Budget budget);

    Optional<Budget> findById(Long id);

    List<Budget> findByUserId(Long userId);

    List<Budget> findByCategoryId(Long categoryId);

    void deleteById(Long id);

    void update(Budget budget);

}
