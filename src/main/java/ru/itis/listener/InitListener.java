package ru.itis.listener;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import ru.itis.repository.*;
import ru.itis.repository.impl.*;
import ru.itis.service.*;
import ru.itis.service.impl.*;
import ru.itis.utils.DatabaseInitializer;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

@WebListener
public class InitListener implements ServletContextListener {

    public void contextInitialized(ServletContextEvent event){

        Properties properties = new Properties();
        try (InputStream inputStream = getClass().getResourceAsStream("/application.properties")) {
            if (inputStream == null) {
                throw new FileNotFoundException("application.properties not found");
            }
            properties.load(inputStream);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        DatabaseInitializer.initDatabase();

        UserRepository userRepository = new UserRepositoryImpl();
        SessionRepository sessionRepository = new SessionRepositoryImpl();
        TransactionRepository transactionRepository = new TransactionRepositoryImpl();
        AccountRepository accountRepository = new AccountRepositoryImpl();
        CategoryRepository categoryRepository = new CategoryRepositoryImpl();

        SecurityService securityService =
                new SecurityServiceImpl(userRepository, sessionRepository, properties);

        AccountServiceImpl accountService =
                new AccountServiceImpl(accountRepository, userRepository);

        CategoryServiceImpl categoryService =
                new CategoryServiceImpl(categoryRepository);

        TransactionServiceImpl transactionService =
                new TransactionServiceImpl(transactionRepository, accountRepository, categoryRepository);

        accountService.setTransactionService(transactionService);
        transactionService.setAccountService(accountService);

        categoryService.setTransactionService(transactionService);
        transactionService.setCategoryService(categoryService);

        UserService userService = new UserServiceImpl(userRepository, sessionRepository);

        event.getServletContext().setAttribute("securityService", securityService);
        event.getServletContext().setAttribute("transactionService", transactionService);
        event.getServletContext().setAttribute("accountService", accountService);
        event.getServletContext().setAttribute("categoryService", categoryService);
        event.getServletContext().setAttribute("userService", userService);
    }
}
