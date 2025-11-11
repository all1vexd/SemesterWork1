package ru.itis.servlet;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.itis.enums.CategoryType;
import ru.itis.model.Account;
import ru.itis.model.Category;
import ru.itis.model.Transaction;
import ru.itis.model.User;
import ru.itis.service.AccountService;
import ru.itis.service.CategoryService;
import ru.itis.service.TransactionService;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@WebServlet("/transactions")
public class TransactionServlet extends HttpServlet {

    private TransactionService transactionService;
    private AccountService accountService;
    private CategoryService categoryService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        this.transactionService = (TransactionService) config.getServletContext().getAttribute("transactionService");
        this.accountService = (AccountService) config.getServletContext().getAttribute("accountService");
        this.categoryService = (CategoryService) config.getServletContext().getAttribute("categoryService");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = (User) request.getAttribute("user");
        List<Transaction> transactions = transactionService.getUserTransactions(user.getId());
        List<Account> accounts = accountService.getAccountsForUser(user.getId());
        List<Category> categories = categoryService.getUserCategories(user.getId());

        request.setAttribute("transactions", transactions);
        request.setAttribute("accounts", accounts);
        request.setAttribute("categories", categories);

        request.getRequestDispatcher("/WEB-INF/views/transactions.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        User user = (User) req.getAttribute("user");
        String action = req.getParameter("action");


        try {
            if ("create".equals(action)) {
                Long transactionId = transactionService.createTransaction(
                        req.getParameter("accountId"),
                        req.getParameter("categoryId"),
                        req.getParameter("amount"),
                        req.getParameter("description"),
                        user.getId()
                );
                req.setAttribute("success", "Транзакция успешно создана (ID: " + transactionId + ")");
            } else if ("delete".equals(action)) {
                transactionService.deleteTransaction(
                        req.getParameter("transactionId"),
                        user.getId()
                );
                req.setAttribute("success", "Транзакция успешно удалена");
            }
        } catch (Exception e) {
            req.getSession().setAttribute("error", e.getMessage());
        }

        res.sendRedirect(req.getContextPath() + "/transactions");
    }


}
