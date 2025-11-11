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
        User user = (User) req.getAttribute("user");
        String action = req.getParameter("action");


        try {
            if ("create".equals(action)) {
                categoryService.createCategory(
                        user.getId(),
                        req.getParameter("name"),
                        req.getParameter("type")
                );
                req.getSession().setAttribute("success", "Категория успешно создана");

            } else if ("delete".equals(action)) {
                Long categoryId = Long.parseLong(req.getParameter("categoryId"));
                categoryService.deleteCategory(
                        user.getId(),
                        categoryId
                );
                req.getSession().setAttribute("success", "Категория удалена");
            }
        } catch (Exception e) {
            req.getSession().setAttribute("error", e.getMessage());
        }

        resp.sendRedirect(req.getContextPath() + "/categories");
    }
}
