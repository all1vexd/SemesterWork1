package ru.itis.servlet;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.itis.model.User;
import ru.itis.service.UserService;

import java.io.IOException;

@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {

    private UserService userService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        this.userService = (UserService) config.getServletContext().getAttribute("userService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        User user = (User) req.getAttribute("user");
        req.setAttribute("user", user);
        req.getRequestDispatcher("/WEB-INF/views/profile.jsp").forward(req, resp);

    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        User user = (User) req.getAttribute("user");
        String action = req.getParameter("action");

        if ("updateProfile".equals(action)) {
            updateProfile(req, resp, user);
        } else if ("changePassword".equals(action)) {
            changePassword(req, resp, user);
        } else {
            doGet(req, resp);
        }
    }

    private void updateProfile(HttpServletRequest req, HttpServletResponse resp, User user) throws ServletException, IOException {
        String email = req.getParameter("email");
        String fullName = req.getParameter("fullName");

        try {
            userService.updateProfile(user.getId(), email, fullName);
            User updateUser = userService.getProfile(user.getId());
            req.setAttribute("user", updateUser);
            req.setAttribute("success", "Профиль успешно обновлен");
        } catch (Exception e) {
            req.setAttribute("error", "Ошибка при обновлении профиля: " + e.getMessage());
        }

        doGet(req, resp);
    }

    private void changePassword(HttpServletRequest req, HttpServletResponse resp, User user) throws ServletException, IOException {
        String oldPassword = req.getParameter("oldPassword");
        String newPassword = req.getParameter("newPassword");
        String confirmPassword = req.getParameter("confirmPassword");

        if (!newPassword.equals(confirmPassword)) {
            req.setAttribute("error", "Новые пароли не совпадают");
            doGet(req, resp);
            return;
        }

        try {
            userService.changePassword(user.getId(), oldPassword, newPassword);
            req.setAttribute("success", "Пароль успешно изменен. Вы будете перенаправлены на страницу входа.");
            req.setAttribute("redirectToLogin", true);
        } catch (Exception e) {
            req.setAttribute("error", "Ошибка при смене пароля: " + e.getMessage());
        }

        doGet(req, resp);
    }
}
