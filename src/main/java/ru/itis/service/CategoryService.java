package ru.itis.service;

import ru.itis.enums.CategoryType;
import ru.itis.model.Category;

import java.util.List;

public interface CategoryService {

    Long createCategory(Category category);

    Category getCategory(Long categoryId);

    List<Category> getUserCategories(Long userId);

    List<Category> getUserCategoriesByType(Long userId, CategoryType type);

    void updateCategory(Category category);

    void deleteCategory(Long categoryId);

}
