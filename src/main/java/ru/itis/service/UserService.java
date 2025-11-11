package ru.itis.service;

import ru.itis.model.User;

public interface UserService {

    User getProfile(Long userId);

    void updateProfile(Long userId, String email, String fullName);

    void changePassword(Long userId, String oldPassword, String newPassword);

    void deleteAccount(Long userId);

    User handleUpdateProfile(String email, String fullName, Long userId);

    void handleChangePassword(String oldPassword, String newPassword, String confirmPassword, Long userId);

}
