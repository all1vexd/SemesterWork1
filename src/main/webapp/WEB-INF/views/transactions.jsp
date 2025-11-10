<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="tag" tagdir="/WEB-INF/tags" %>

<tag:layout title="Транзакции" additional="transactions.css">
    <div class="transactions-container">
        <h1>Управление транзакциями</h1>

        <c:if test="${not empty success}">
            <div class="success-message">${success}</div>
        </c:if>

        <c:if test="${not empty error}">
            <div class="error-message">${error}</div>
        </c:if>

        <div class="create-section">
            <h2>➕ Новая транзакция</h2>
            <form action="${pageContext.request.contextPath}/transactions" method="POST" class="transaction-form">
                <input type="hidden"
                       name="action"
                       value="create">

                <div class="form-grid">
                    <div class="form-group">
                        <label for="accountId">Счет</label>
                        <select id="accountId"
                                name="accountId"
                                required>
                            <option value="">Выберите счет</option>
                            <c:forEach var="account" items="${accounts}">
                                <option value="${account.id}">${account.name}</option>
                            </c:forEach>
                        </select>
                    </div>

                    <div class="form-group">
                        <label for="categoryId">Категория</label>
                        <select id="categoryId" name="categoryId" required>
                            <option value="">Выберите категорию</option>
                            <c:forEach var="category" items="${categories}">
                                <option value="${category.id}">${category.name}</option>
                            </c:forEach>
                        </select>
                    </div>

                    <div class="form-group">
                        <label for="amount">Сумма</label>
                        <input type="number"
                               id="amount"
                               name="amount"
                               step="0.01"
                               min="0.01"
                               placeholder="0.00"
                               required>
                    </div>
                </div>

                <div class="form-group">
                    <label for="description">Описание</label>
                    <input type="text"
                           id="description"
                           name="description"
                           placeholder="Необязательное описание">
                </div>

                <button type="submit" class="btn btn-primary">Создать транзакцию</button>
            </form>
        </div>

        <div class="transactions-list">
            <h2>📋 История транзакций</h2>

            <c:if test="${empty transactions}">
                <div class="empty-state">
                    <p>У вас пока нет транзакций</p>
                    <p class="text-muted">Создайте первую транзакцию выше</p>
                </div>
            </c:if>

            <c:if test="${not empty transactions}">
                <div class="transactions-cards">
                    <c:forEach var="transaction" items="${transactions}">
                        <c:set var="amountValue" value="${transaction.amount}" />
                        <c:choose>
                            <c:when test="${amountValue != null}">
                                <c:set var="isIncome" value="${amountValue.doubleValue() > 0}" />
                                <c:set var="displayAmount" value="${amountValue}" />
                            </c:when>
                            <c:otherwise>
                                <c:set var="isIncome" value="false" />
                                <c:set var="displayAmount" value="0" />
                            </c:otherwise>
                        </c:choose>

                        <div class="transaction-card ${isIncome ? 'income-card' : 'expense-card'}">
                            <div class="transaction-header">
                                <div class="transaction-amount ${isIncome ? 'income' : 'expense'}">
                                    <c:choose>
                                        <c:when test="${isIncome}">
                                            +<fmt:formatNumber value="${displayAmount}" type="currency" currencyCode="RUB"/>
                                        </c:when>
                                        <c:otherwise>
                                            <fmt:formatNumber value="${displayAmount}" type="currency" currencyCode="RUB"/>
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                                <div class="transaction-date">
                                    ${transaction.transactionDate.toLocalDate().toString()} ${transaction.transactionDate.toLocalTime().withNano(0).toString()}
                                </div>
                            </div>

                            <div class="transaction-details">
                                <div class="detail-item">
                                    <span class="label">Счет:</span>
                                    <span class="value">
                                        <c:forEach var="account" items="${accounts}">
                                            <c:if test="${account.id == transaction.accountId}">${account.name}</c:if>
                                        </c:forEach>
                                    </span>
                                </div>

                                <div class="detail-item">
                                    <span class="label">Категория:</span>
                                    <span class="value category ${isIncome ? 'income-cat' : 'expense-cat'}">
                                        <c:forEach var="category" items="${categories}">
                                            <c:if test="${category.id == transaction.categoryId}">${category.name}</c:if>
                                        </c:forEach>
                                    </span>
                                </div>

                                <c:if test="${not empty transaction.description}">
                                    <div class="detail-item">
                                        <span class="label">Описание:</span>
                                        <span class="value">${transaction.description}</span>
                                    </div>
                                </c:if>
                            </div>

                            <div class="transaction-actions">
                                <form action="${pageContext.request.contextPath}/transactions" method="POST"
                                      onsubmit="return confirm('Удалить эту транзакцию?')">
                                    <input type="hidden"
                                           name="action"
                                           value="delete">
                                    <input type="hidden"
                                           name="transactionId"
                                           value="${transaction.id}">
                                    <button type="submit" class="btn-delete">🗑️ Удалить</button>
                                </form>
                            </div>
                        </div>
                    </c:forEach>
                </div>
            </c:if>
        </div>

        <div class="actions">
            <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-outline">← На главную</a>
        </div>
    </div>
</tag:layout>