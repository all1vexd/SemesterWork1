package ru.itis.service.impl;

import jakarta.servlet.http.HttpServletRequest;
import ru.itis.enums.CategoryType;
import ru.itis.model.Category;
import ru.itis.repository.CategoryRepository;
import ru.itis.service.CategoryService;
import ru.itis.service.TransactionService;

import java.util.List;
import java.util.stream.Collectors;

public class CategoryServiceImpl implements CategoryService {

    private CategoryRepository categoryRepository;
    private TransactionService transactionService;


    public CategoryServiceImpl(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public void setTransactionService(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @Override
    public Long createCategory(Category category) {
        return categoryRepository.save(category);
    }

    @Override
    public Category getCategory(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));
    }

    @Override
    public List<Category> getUserCategories(Long userId) {
        return categoryRepository.findByUserId(userId);
    }

    @Override
    public List<Category> getUserCategoriesByType(Long userId, CategoryType type) {
        return categoryRepository.findByUserId(userId).stream()
                .filter(category -> category.getType() == type)
                .collect(Collectors.toList());
    }

    @Override
    public void updateCategory(Category category) {
        categoryRepository.update(category);
    }

    @Override
    public void deleteCategory(Long categoryId) {
        categoryRepository.delete(categoryId);
    }

    @Override
    public void createCategory(Long userId, String name, String typeStr) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Название категории не может быть пустым");
        }
        if (typeStr == null) {
            throw new IllegalArgumentException("Тип категории не указан");
        }

        CategoryType type;
        try {
            type = CategoryType.valueOf(typeStr);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Некорректный тип категории");
        }

        Category category = new Category();
        category.setUserId(userId);
        category.setName(name);
        category.setType(type);

        categoryRepository.save(category);
    }

    @Override
    public void deleteCategory(Long userId, Long categoryId) {

        Category category = getCategory(categoryId);

        if (!category.getUserId().equals(userId)) {
            throw new SecurityException("У вас нет доступа к этой категории");
        }

        if (transactionService.hasTransactionsWithCategory(categoryId)) {
            throw new IllegalArgumentException(
                    "Нельзя удалить категорию, с которой связаны транзакции"
            );
        }

        categoryRepository.delete(categoryId);
    }
}
