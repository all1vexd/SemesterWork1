<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="tag" tagdir="/WEB-INF/tags" %>

<tag:layout title="Профиль" additional="profile.css">
    <div class="profile-container">
        <h1>Профиль пользователя</h1>

        <c:if test="${not empty success}">
            <div class="success-message">${success}</div>
        </c:if>

        <c:if test="${not empty error}">
            <div class="error-message">${error}</div>
        </c:if>

        <div class="profile-sections">
            <div class="profile-section">
                <h2>Основная информация</h2>
                <form action="${pageContext.request.contextPath}/profile" method="post">

                    <input type="hidden" name="action" value="updateProfile">

                    <div class="form-group">
                        <label for="fullName">ФИО:</label>
                        <input type="text"
                               id="fullName"
                               name="fullName"
                               value="${user.fullName}"
                               required>
                    </div>

                    <div class="form-group">
                        <label for="email">Email:</label>
                        <input type="email"
                               id="email"
                               name="email"
                               value="${user.email}"
                               required>
                    </div>

                    <div class="form-group">
                        <label>Дата регистрации:</label>
                        <p class="readonly-field">
                            ${user.registrationDate.dayOfMonth}.${user.registrationDate.monthValue}.${user.registrationDate.year}
                            ${user.registrationDate.hour}:${user.registrationDate.minute < 10 ? '0' : ''}${user.registrationDate.minute}
                        </p>
                    </div>

                    <button type="submit" class="btn btn-primary">Обновить профиль</button>

                </form>
            </div>

            <div class="profile-section">
                <h2>Смена пароля</h2>
                <form action="${pageContext.request.contextPath}/profile" method="POST">
                    <input type="hidden" name="action" value="changePassword">

                    <div class="form-group">
                        <label for="oldPassword">Текущий пароль:</label>
                        <input type="password"
                               id="oldPassword"
                               name="oldPassword"
                               required>
                    </div>

                    <div class="form-group">
                        <label for="newPassword">Новый пароль:</label>
                        <input type="password"
                               id="newPassword"
                               name="newPassword"
                               required>
                    </div>

                    <div class="form-group">
                        <label for="confirmPassword">Подтвердите новый пароль:</label>
                        <input type="password"
                               id="confirmPassword"
                               name="confirmPassword"
                               required>
                    </div>

                    <button type="submit" class="btn btn-primary">Сменить пароль</button>

                </form>
            </div>
        </div>

        <div class="profile-actions">
            <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-outline">На главную</a>
        </div>
    </div>

    <c:if test="${redirectToLogin}">
        <script>
            console.log('Перенаправление на страницу входа через 3 секунды...');
            setTimeout(function() {
                window.location.href = '${pageContext.request.contextPath}/login';
            }, 3000);
        </script>
    </c:if>
</tag:layout>