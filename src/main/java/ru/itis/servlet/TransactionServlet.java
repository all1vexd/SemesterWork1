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
        List<Account> accounts = accountService.getUserAccounts(user.getId());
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

        if ("create".equals(action)) {
            createTransaction(req, res, user);
        } else if ("delete".equals(action)) {
            deleteTransaction(req, res, user);
        } else {
            doGet(req, res);
        }
    }

    private void createTransaction(HttpServletRequest req, HttpServletResponse res, User user) throws ServletException, IOException {

        String accountIdStr = req.getParameter("accountId");
        String categoryIdStr = req.getParameter("categoryId");
        String amountStr = req.getParameter("amount");
        String description = req.getParameter("description");
        String transactionDateStr = req.getParameter("transactionId");

        if (accountIdStr == null || categoryIdStr == null || amountStr == null) {
            throw new IllegalArgumentException("Не все обязательные поля заполнены");
        }

        Long accountId, categoryId;
        BigDecimal amount;

        try {
            accountId = Long.parseLong(accountIdStr);
            categoryId = Long.parseLong(categoryIdStr);
            amount = new BigDecimal(amountStr);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Некорректный формат числовых значений");
        }

        Account account = accountService.getAccount(accountId);
        if (!account.getUserId().equals(user.getId())) {
            throw new SecurityException("У вас нет доступа к этому счету");
        }

        Category category = categoryService.getCategory(categoryId);
        if (!category.getUserId().equals(user.getId())) {
            throw new SecurityException("У вас нет доступа к этой категории");
        }

        if (category.getType() == CategoryType.EXPENSE) {
            BigDecimal currentBalance = transactionService.calculateAccountBalance(accountId);
            if (currentBalance.compareTo(amount) < 0) {
                throw new IllegalArgumentException("Недостаточно средств на счете для выполнения операции");
            }
        }

        Transaction transaction = new Transaction();
        transaction.setUserId(user.getId());
        transaction.setAccountId(accountId);
        transaction.setCategoryId(categoryId);
        transaction.setAmount(amount);
        transaction.setDescription(description != null ? description.trim() : "");

        if (transactionDateStr != null && !transactionDateStr.trim().isEmpty()) {
            try {
                LocalDateTime transactionDate = LocalDateTime.parse(transactionDateStr);
                transaction.setTransactionDate(transactionDate);
            } catch (Exception e) {
                throw new IllegalArgumentException("Некорректный формат даты");
            }
        } else {
            transaction.setTransactionDate(LocalDateTime.now());
        }

        Long transactionId = transactionService.addTransaction(transaction);

        req.setAttribute("success", "Транзакция успешно создана (ID: " + transactionId + ")");
        doGet(req, res);
    }

    private void deleteTransaction(HttpServletRequest req, HttpServletResponse res, User user) throws ServletException, IOException {
        String transactionIdStr = req.getParameter("transactionId");

        if (transactionIdStr == null) {
            throw new IllegalArgumentException("ID транзакции не указан");
        }

        Long transactionId;
        try {
            transactionId = Long.parseLong(transactionIdStr);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Некорректный ID транзакции");
        }

        Transaction transaction = transactionService.getTransaction(transactionId);
        if (!transaction.getUserId().equals(user.getId())) {
            throw new SecurityException("У вас нет доступа к этой транзакции");
        }

        transactionService.deleteTransaction(transactionId);

        req.setAttribute("success", "Транзакция успешно удалена");

        doGet(req, res);
    }

}
