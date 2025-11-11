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
        try {
            if ("updateProfile".equals(action)) {
                user = userService.handleUpdateProfile(
                        req.getParameter("email"),
                        req.getParameter("fullName"),
                        user.getId()
                );
                req.setAttribute("user", user);
                req.setAttribute("success", "Профиль успешно обновлен");
            } else if ("changePassword".equals(action)) {
                userService.handleChangePassword(
                        req.getParameter("oldPassword"),
                        req.getParameter("newPassword"),
                        req.getParameter("confirmPassword"),
                        user.getId()
                );
                req.setAttribute("success", "Пароль успешно изменен. Вы будете перенаправлены на страницу входа.");
                req.setAttribute("redirectToLogin", true);
            }
        } catch (Exception e) {
            req.getSession().setAttribute("error", e.getMessage());
        }

        resp.sendRedirect(req.getContextPath() + "/profile");
    }

}
