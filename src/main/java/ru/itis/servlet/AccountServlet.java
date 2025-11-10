package ru.itis.servlet;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.itis.model.Account;
import ru.itis.model.User;
import ru.itis.service.AccountService;
import ru.itis.service.TransactionService;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/accounts")
public class AccountServlet extends HttpServlet {

    private AccountService accountService;
    private TransactionService transactionService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        this.accountService = (AccountService) config.getServletContext().getAttribute("accountService");
        this.transactionService = (TransactionService) config.getServletContext().getAttribute("transactionService");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = (User) request.getAttribute("user");
        List<Account> accounts = accountService.getUserAccounts(user.getId());

        Map<Long, BigDecimal> accountBalances = new HashMap<>();
        for (Account account : accounts) {
            BigDecimal currentBalance = transactionService.calculateAccountBalance(account.getId());
            accountBalances.put(account.getId(), currentBalance);
        }

        request.setAttribute("accounts", accounts);
        request.setAttribute("accountBalances", accountBalances);

        request.getRequestDispatcher("/WEB-INF/views/account.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        User user = (User) req.getAttribute("user");
        String action = req.getParameter("action");

        if ("create".equals(action)) {
            createAccount(req, res, user);
        } else if ("updateBalance".equals(action)) {
            updateAccount(req, res, user);
        } else if ("delete".equals(action)) {
            deleteAccount(req, res, user);
        } else {
            doGet(req, res);
        }
    }

    private void createAccount(HttpServletRequest req, HttpServletResponse res, User user) throws ServletException, IOException {
        String name = req.getParameter("name");
        String currency = req.getParameter("currency");
        String initialBalanceStr = req.getParameter("initialBalance");

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Название счета не может быть пустым");
        }

        BigDecimal initialBalance;
        try {
            initialBalance = new BigDecimal(initialBalanceStr);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Некорректная сумма начального баланса");
        }

        Account account = new Account();
        account.setUserId(user.getId());
        account.setName(name.trim());
        account.setCurrency(currency);
        account.setInitialBalance(initialBalance);

        accountService.createAccount(account);
        req.setAttribute("success", "Счет успешно создан");

        doGet(req, res);

    }

    private void updateAccount(HttpServletRequest req, HttpServletResponse res, User user) throws ServletException, IOException {
        String accountStr = req.getParameter("accountId");
        String newBalanceStr = req.getParameter("newBalance");

        if (accountStr == null) {
            throw new IllegalArgumentException("ID счета не указан");
        }

        Long accountId;
        try {
            accountId = Long.parseLong(accountStr);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Некорректный ID счета");
        }

        Account account = accountService.getAccount(accountId);
        if (!account.getUserId().equals(user.getId())) {
            throw new SecurityException("У вас нет доступа к этому счету");
        }

        BigDecimal newBalance;
        try {
            newBalance = new BigDecimal(newBalanceStr);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Некорректная сумма баланса");
        }

        accountService.updateAccountBalance(accountId, newBalance);
        req.setAttribute("success", "Баланс счета успешно обновлен");

        doGet(req, res);
    }

    private void deleteAccount(HttpServletRequest req, HttpServletResponse res, User user) throws ServletException, IOException {
        String accountStr = req.getParameter("accountId");

        if (accountStr == null) {
            throw new IllegalArgumentException("ID счета не указан");
        }

        Long accountId;
        try {
            accountId = Long.parseLong(accountStr);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Некорректный ID счета");
        }

        accountService.deleteAccount(accountId);
        req.setAttribute("success", "Счет успешно удален");

        doGet(req, res);
    }

}
