package ru.itis.servlet;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.itis.enums.CategoryType;
import ru.itis.model.Category;
import ru.itis.model.User;
import ru.itis.service.CategoryService;
import ru.itis.service.TransactionService;

import java.io.IOException;
import java.util.List;

@WebServlet("/categories")
public class CategoryServlet extends HttpServlet {

    private CategoryService categoryService;
    private TransactionService transactionService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        this.categoryService = (CategoryService) config.getServletContext().getAttribute("categoryService");
        this.transactionService = (TransactionService) config.getServletContext().getAttribute("transactionService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = (User) req.getAttribute("user");

        List<Category> categories = categoryService.getUserCategories(user.getId());
        List<Category> incomeCategory = categoryService.getUserCategoriesByType(user.getId(), CategoryType.INCOME);
        List<Category> expenseCategory = categoryService.getUserCategoriesByType(user.getId(), CategoryType.EXPENSE);

        req.setAttribute("categories", categories);
        req.setAttribute("incomeCategories", incomeCategory);
        req.setAttribute("expenseCategories", expenseCategory);

        req.getRequestDispatcher("/WEB-INF/views/categories.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        String action = req.getParameter("action");

        if ("create".equals(action)) {
            createCategory(req, resp, user);
        } else if ("delete".equals(action)) {
            deleteCategory(req, resp, user);
        } else {
            doGet(req, resp);
        }
    }

    private void createCategory(HttpServletRequest req, HttpServletResponse resp, User user) throws ServletException, IOException {
        String name = req.getParameter("name");
        String typeStr = req.getParameter("type");

        if (name == null || name.trim().isEmpty()) {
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
        category.setUserId(user.getId());
        category.setName(name);
        category.setType(type);

        categoryService.createCategory(category);
        req.setAttribute("success", "Категория успешно создана");

        doGet(req, resp);
    }

    private void deleteCategory(HttpServletRequest req, HttpServletResponse resp, User user) throws ServletException, IOException {
        String categoryIdStr = req.getParameter("categoryId");

        if (categoryIdStr == null) {
            throw new IllegalArgumentException("ID категории не указан");
        }

        Long categoryId;
        try {
            categoryId = Long.parseLong(categoryIdStr);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Некорректный ID категории");
        }

        Category category = categoryService.getCategory(categoryId);
        if (!category.getUserId().equals(user.getId())) {
            throw new SecurityException("У вас нет доступа к этой категории");
        }

        if (transactionService.hasTransactionsWithCategory(categoryId)) {
            throw new IllegalArgumentException("Нельзя удалить категорию, с которой связаны транзакции. Сначала удалите или измените транзакции.");
        }

        categoryService.deleteCategory(categoryId);
        req.setAttribute("success", "Категория успешно удалена");

        doGet(req, resp);
    }
}
