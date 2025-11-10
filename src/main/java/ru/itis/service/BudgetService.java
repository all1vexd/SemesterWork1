package ru.itis.service;

import ru.itis.model.Budget;
import ru.itis.model.BudgetAlert;

import java.math.BigDecimal;
import java.util.List;

public interface BudgetService {

    Long createBudget(Budget budget);

    Budget getBudget(Long budgetId);

    List<Budget> getUserBudgets(Long userId);

    void updateBudget(Budget budget);

    void deleteBudget(Long budgetId);

    BigDecimal getBudgetSpending(Long budgetId);

    boolean isBudgetExceeded(Long budgetId);

    List<BudgetAlert> getBudgetAlerts(Long userId);
}
