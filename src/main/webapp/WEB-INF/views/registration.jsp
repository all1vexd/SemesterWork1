<%--
  Created by IntelliJ IDEA.
  User: Huawei
  Date: 09.11.2025
  Time: 3:17
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="tag" tagdir="/WEB-INF/tags"%>
<tag:layout title="Registration" additional="auth-register.css">
    <div class="container">
        <h2>Регистрация</h2>

        <div class="form-container">
            <c:if test="${not empty error}">
                <div class="error-message">${error}</div>
            </c:if>

            <form action="${pageContext.request.contextPath}/registration" method="POST">

                <div class="form-group">
                    <label for="fullName">ФИО пользователя</label>
                    <input type="text"
                           id="fullName"
                           name="fullName"
                           value="${param.fullName}"
                           required
                           placeholder="Введите ваше ФИО">
                </div>

                <div class="form-group">
                    <label for="email">Email пользователя:</label>
                    <input type="email"
                           id="email"
                           name="email"
                           value="${param.email}"
                           required
                           placeholder="Введите ваш email...">
                </div>

                <div class="form-group">
                    <label for="password">Пароль:</label>
                    <input type="password"
                           id="password"
                           name="password"
                           required
                           placeholder="Введите пароль...">
                </div>

                <div class="form-group">
                    <label for="passwordRepeat">Подтвердите пароль:</label>
                    <input type="password"
                           id="passwordRepeat"
                           name="passwordRepeat"
                           required
                           placeholder="Введите пароль...">
                </div>

                <button type="submit" class="btn">Зарегистрироваться</button>

                <div class="login-link">
                    Уже есть аккаунт?<a href="${pageContext.request.contextPath}/login">Войти</a>
                </div>

            </form>
        </div>
    </div>
</tag:layout>