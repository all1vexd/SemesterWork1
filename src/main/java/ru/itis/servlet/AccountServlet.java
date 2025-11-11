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
import ru.itis.service.UserService;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/accounts")
public class AccountServlet extends HttpServlet {

    private AccountService accountService;
    private UserService userService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        accountService = (AccountService) config.getServletContext().getAttribute("accountService");
        userService = (UserService) config.getServletContext().getAttribute("userService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = (User) req.getAttribute("user");
        Long userId = user.getId();

        List<Account> accounts = accountService.getAccountsForUser(userId);
        req.setAttribute("accounts", accounts);

        Map<Long, List<User>> participantsMap = new HashMap<>();
        for (Account account : accounts) {
            List<User> participants = accountService.getParticipants(account.getId(), userId);
            participantsMap.put(account.getId(), participants);
        }
        req.setAttribute("participantsMap", participantsMap);

        req.getRequestDispatcher("/WEB-INF/views/account.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = (User) req.getAttribute("user");

        String action = req.getParameter("action");

        try {
            if ("create".equals(action)) {
                accountService.handleCreateAccount(
                        req.getParameter("name"),
                        req.getParameter("currency"),
                        req.getParameter("initialBalance"),
                        user.getId()
                );
                req.getSession().setAttribute("success", "Счет создан!");
            } else if ("updateBalance".equals(action)) {
                accountService.handleUpdateBalance(
                        req.getParameter("accountId"),
                        req.getParameter("newBalance"),
                        user.getId()
                );
                req.getSession().setAttribute("success", "Баланс обновлен!");
            } else if ("delete".equals(action)) {
                accountService.handleDeleteAccount(
                        req.getParameter("accountId"),
                        user.getId()
                );
                req.getSession().setAttribute("success", "Счет удалён!");
            } else if ("addParticipant".equals(action)) {
                accountService.handleAddParticipant(
                        req.getParameter("accountId"),
                        req.getParameter("email"),
                        user.getId()
                );
                req.getSession().setAttribute("success", "Участник добавлен!");
            } else if ("removeParticipant".equals(action)) {
                accountService.handleRemoveParticipant(
                        req.getParameter("accountId"),
                        req.getParameter("participantId"),
                        user.getId()
                );
                req.getSession().setAttribute("success", "Участник удалён!");
            } else {
                req.getSession().setAttribute("error", "Неизвестное действие");
            }

        } catch (Exception e) {
            req.getSession().setAttribute("error", e.getMessage());
        }

        resp.sendRedirect(req.getContextPath() + "/accounts");
    }

}
