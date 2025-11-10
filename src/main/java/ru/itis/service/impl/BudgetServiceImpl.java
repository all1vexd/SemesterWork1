package ru.itis.service.impl;

import ru.itis.model.Budget;
import ru.itis.model.BudgetAlert;
import ru.itis.model.Transaction;
import ru.itis.repository.BudgetRepository;
import ru.itis.repository.TransactionRepository;
import ru.itis.repository.impl.TransactionRepositoryImpl;
import ru.itis.service.BudgetService;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

public class BudgetServiceImpl implements BudgetService {

    private final BudgetRepository budgetRepository;
    private final TransactionRepository transactionRepository;

    public BudgetServiceImpl(BudgetRepository budgetRepository) {
        this.budgetRepository = budgetRepository;
        this.transactionRepository = new TransactionRepositoryImpl();
    }

    @Override
    public Long createBudget(Budget budget) {
        return budgetRepository.save(budget);
    }

    @Override
    public Budget getBudget(Long budgetId) {
        return budgetRepository.findById(budgetId)
                .orElseThrow(() -> new IllegalArgumentException("Budget not found"));
    }

    @Override
    public List<Budget> getUserBudgets(Long userId) {
        return budgetRepository.findByUserId(userId);
    }

    @Override
    public void updateBudget(Budget budget) {
        budgetRepository.update(budget);
    }

    @Override
    public void deleteBudget(Long budgetId) {
        budgetRepository.deleteById(budgetId);
    }

    @Override
    public BigDecimal getBudgetSpending(Long budgetId) {
        Budget budget = getBudget(budgetId);
        List<Transaction> transactions = transactionRepository.findByCategoryId(budget.getCategoryId()).stream()
                .filter(t -> t.getTransactionDate().isAfter(budget.getStartDate()))
                .filter(t -> t.getTransactionDate().isBefore(budget.getEndDate()))
                .collect(Collectors.toList());

        return transactions.stream()
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public boolean isBudgetExceeded(Long budgetId) {
        Budget budget = getBudget(budgetId);
        BigDecimal budgetSpending = getBudgetSpending(budgetId);
        return budgetSpending.compareTo(budget.getLimitAmount()) > 0;
    }

    @Override
    public List<BudgetAlert> getBudgetAlerts(Long userId) {
        return null;
    }
}
