package ru.itis.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.itis.model.Account;
import ru.itis.model.Category;
import ru.itis.model.Transaction;
import ru.itis.model.User;
import ru.itis.service.AccountService;
import ru.itis.service.CategoryService;
import ru.itis.service.SecurityService;
import ru.itis.service.TransactionService;
import ru.itis.utils.CookieUtil;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@WebServlet("/dashboard")
public class DashBoardServlet extends HttpServlet {

    private SecurityService securityService;
    private TransactionService transactionService;
    private AccountService accountService;
    private CategoryService categoryService;

    @Override
    public void init() throws ServletException {
        this.securityService = (SecurityService) getServletContext().getAttribute("securityService");
        this.transactionService = (TransactionService) getServletContext().getAttribute("transactionService");
        this.accountService = (AccountService) getServletContext().getAttribute("accountService");
        this.categoryService = (CategoryService) getServletContext().getAttribute("categoryService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        User user = (User) req.getAttribute("user");

        List<Account> accounts = accountService.getAccountsForUser(user.getId());
        BigDecimal totalBalance = accountService.calculateTotalBalance(accounts);
        List<Transaction> recentTransactions = transactionService.getRecentTransactions(user.getId(), 5);
        Map<String, BigDecimal> categorySpending = transactionService.getCategorySpending(user.getId());
        List<Category> categories = categoryService.getUserCategories(user.getId());

        req.setAttribute("categories", categories);
        req.setAttribute("user", user);
        req.setAttribute("accounts", accounts);
        req.setAttribute("totalBalance", totalBalance);
        req.setAttribute("recentTransactions", recentTransactions);
        req.setAttribute("categorySpending", categorySpending);

        req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req, resp);
    }
}
