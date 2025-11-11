<%--
  Created by IntelliJ IDEA.
  User: Huawei
  Date: 10.11.2025
  Time: 15:34
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="tag" tagdir="/WEB-INF/tags" %>
<tag:layout title="Мои счета" additional="accounts.css">
    <div class="accounts-container">
        <h1>Мои счета</h1>

        <c:if test="${not empty success}">
            <div class="success-message">${success}</div>
        </c:if>

        <c:if test="${not empty error}">
            <div class="error-message">${error}</div>
        </c:if>

        <div class="create-account-section">
            <h2>Создать новый счет</h2>
            <form action="${pageContext.request.contextPath}/accounts" method="POST" class="account-form">

                <input type="hidden" name="action" value="create">

                <div class="form-row">
                    <div class="form-group">
                        <label for="name">Название счета:</label>
                        <input type="text"
                               id="name"
                               name="name"
                               required>
                    </div>

                    <div class="form-group">
                        <label for="currency">Валюта:</label>
                        <select id="currency"
                                name="currency"
                                required>
                            <option value="RUB">RUB</option>
                            <option value="USD">USD</option>
                            <option value="EUR">EUR</option>
                        </select>
                    </div>

                    <div class="form-group">
                        <label for="initialBalance">Начальный баланс:</label>
                        <input type="number"
                               id="initialBalance"
                               name="initialBalance"
                               step="0.01"
                               required>
                    </div>
                </div>

                <button type="submit" class="btn btn-primary">Создать счет</button>
            </form>
        </div>

        <div class="accounts-list-section">
            <h2>Мои счета</h2>

            <c:if test="${empty accounts}">
                <div class="empty-state">
                    <p>У вас пока нет счетов</p>
                </div>
            </c:if>

            <c:if test="${not empty accounts}">
                <div class="accounts-grid">
                    <c:forEach var="account" items="${accounts}">
                        <div class="account-card">

                            <div class="account-header">
                                <h3>${account.name}</h3>
                                <span class="account-currency">${account.currency}</span>
                            </div>

                            <div class="account-balance">
                                <div class="initial-balance">
                                    Начальный: <fmt:formatNumber value="${account.initialBalance}" type="currency" currencyCode="${account.currency}"/>
                                </div>
                                <div class="current-balance">
                                    Текущий: <fmt:formatNumber value="${accountBalances[account.id]}" type="currency" currencyCode="${account.currency}"/>
                                </div>
                            </div>

                            <div class="account-participants">

                                <h4>Участники счета</h4>

                                <c:if test="${empty participantsMap[account.id]}">
                                    <p class="text-muted">Нет участников</p>
                                </c:if>

                                <c:if test="${not empty participantsMap[account.id]}">
                                    <ul class="participants-list">
                                        <c:forEach var="p" items="${participantsMap[account.id]}">

                                            <li class="participant-item">
                                                <span>${p.fullName} (${p.email})</span>

                                                <c:if test="${p.id != sessionScope.user.id}">
                                                    <form action="${pageContext.request.contextPath}/accounts"
                                                          method="POST"
                                                          class="remove-participant-form"
                                                          onsubmit="return confirm('Удалить участника?')">

                                                        <input type="hidden" name="action" value="removeParticipant"/>
                                                        <input type="hidden" name="accountId" value="${account.id}">
                                                        <input type="hidden" name="participantId" value="${p.id}">
                                                        <button type="submit" class="btn-small btn-danger">Удалить</button>
                                                    </form>
                                                </c:if>

                                            </li>

                                        </c:forEach>
                                    </ul>
                                </c:if>

                                <form action="${pageContext.request.contextPath}/accounts"
                                      method="POST"
                                      class="add-participant-form">

                                    <input type="hidden" name="action" value="addParticipant"/>
                                    <input type="hidden" name="accountId" value="${account.id}"/>

                                    <input type="email"
                                           name="email"
                                           placeholder="Email участника"
                                           required>

                                    <button type="submit" class="btn-small btn-outline">
                                        Добавить
                                    </button>
                                </form>
                            </div>


                            <div class="account-actions">
                                <form action="${pageContext.request.contextPath}/accounts" method="POST" class="balance-form">
                                    <input type="hidden" name="action" value="updateBalance">
                                    <input type="hidden" name="accountId" value="${account.id}">

                                    <div class="balance-input-group">
                                        <input type="number"
                                               name="newBalance"
                                               step="10"
                                               value="${account.initialBalance}"
                                               required>
                                        <button type="submit" class="btn btn-outline">Обновить баланс</button>
                                    </div>
                                </form>

                                <form action="${pageContext.request.contextPath}/accounts" method="POST" onsubmit="return confirm('Вы уверены, что хотите удалить счет?')">
                                    <input type="hidden" name="action" value="delete">
                                    <input type="hidden" name="accountId" value="${account.id}">
                                    <button type="submit" class="btn btn-danger">Удалить</button>
                                </form>
                            </div>
                        </div>
                    </c:forEach>
                </div>
            </c:if>
        </div>

        <div class="accounts-actions">
            <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-outline">На главную</a>
        </div>
    </div>
</tag:layout>