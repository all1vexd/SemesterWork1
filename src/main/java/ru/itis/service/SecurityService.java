package ru.itis.service;

import ru.itis.model.User;

public interface SecurityService {

    String registerUser(String email, String password, String passwordRepeat, String fullName);

    String loginUser(String email, String password);

    User getUser(String sessionId);

}
