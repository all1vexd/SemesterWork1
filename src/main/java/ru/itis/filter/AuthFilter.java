package ru.itis.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.itis.exceptions.AuthException;
import ru.itis.model.User;
import ru.itis.service.SecurityService;
import ru.itis.utils.CookieUtil;

import java.io.IOException;
import java.util.List;

@WebFilter("/*")
public class AuthFilter extends HttpFilter {

    private final List<String> protectedPaths;
    private SecurityService securityService;

    public AuthFilter() {
        this.protectedPaths = List.of(
                "/dashboard",
                "/profile",
                "/accounts",
                "/transactions",
                "/categories"
        );
    }

    @Override
    public void init(FilterConfig config) throws ServletException {
        this.securityService = (SecurityService) config.getServletContext().getAttribute("securityService");
    }

    @Override
    public void doFilter(HttpServletRequest req, HttpServletResponse res, FilterChain chain) throws IOException, ServletException {
        if (!protectedPaths.contains(req.getServletPath())) {
            chain.doFilter(req, res);
            return;
        }

        String sessionId = CookieUtil.getSessionIdFromCookie(req);

        if (sessionId == null) {
            res.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        User user;
        try {
            user = securityService.getUser(sessionId);
        } catch (AuthException e) {
            res.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        req.setAttribute("user", user);
        req.setAttribute("userId", user.getId());
        chain.doFilter(req, res);
    }
}
