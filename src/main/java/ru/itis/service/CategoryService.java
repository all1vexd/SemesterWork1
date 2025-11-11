package ru.itis.service;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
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

    void createCategory(Long userId, String name, String typeStr);

    void deleteCategory(Long userId, Long categoryId);

}
