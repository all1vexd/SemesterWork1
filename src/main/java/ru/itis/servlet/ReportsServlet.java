package ru.itis.servlet;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.itis.model.User;
import ru.itis.service.TransactionService;

import java.io.IOException;

@WebServlet("/reports")
public class ReportsServlet extends HttpServlet {

    private TransactionService transactionService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        this.transactionService = (TransactionService) config.getServletContext().getAttribute("transactionService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = (User) req.getAttribute("user");


        req.getRequestDispatcher("/WEB-INF/views/reports.jsp").forward(req, resp);
    }
}
