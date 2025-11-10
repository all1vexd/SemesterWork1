<%--
  Created by IntelliJ IDEA.
  User: Huawei
  Date: 31.10.2025
  Time: 17:51
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="tag" tagdir="/WEB-INF/tags" %>
<tag:layout title="Login" additional="registration-login.css">
    <div class="container">
        <h2>Вход</h2>

        <div class="form-container">
            <c:if test="${not empty error}">
                <div class="error-message">${error}</div>
            </c:if>

            <form action="${pageContext.request.contextPath}/login" method="POST">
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

                <button type="submit" class="btn">Войти</button>

                <div class="login-link">
                    Еще нет аккаунта?<a href="${pageContext.request.contextPath}/registration">Зарегистрироваться</a>
                </div>

            </form>
        </div>
    </div>
</tag:layout>