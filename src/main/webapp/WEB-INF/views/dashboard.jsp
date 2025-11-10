<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="tag" tagdir="/WEB-INF/tags" %>
<tag:layout title="Дашборд" additional="dashboard.css">
    <div class="dashboard-container">
        <div class="dashboard-header">
            <div class="user-welcome">
                <h1>Добро пожаловать, ${user.fullName}!</h1>
                <p class="welcome-subtitle">Обзор ваших финансов</p>
            </div>
            <div class="header-actions">
                <a href="${pageContext.request.contextPath}/profile" class="btn btn-outline">Профиль</a>
                <a href="${pageContext.request.contextPath}/logout" class="btn btn-secondary">Выйти</a>
            </div>
        </div>

        <c:if test="${not empty error}">
            <div class="error-message">
                    ${error}
            </div>
        </c:if>

        <div class="stats-grid">
            <div class="stat-card balance-card">
                <div class="stat-icon">💰</div>
                <div class="stat-info">
                    <h3>Общий баланс</h3>
                    <div class="stat-value">
                        <fmt:formatNumber value="${totalBalance}" type="currency" currencyCode="RUB" />
                    </div>
                </div>
            </div>

            <div class="stat-card">
                <div class="stat-icon">🏦</div>
                <div class="stat-info">
                    <h3>Счета</h3>
                    <div class="stat-value">${accounts.size()}</div>
                    <div class="stat-label">активных счетов</div>
                </div>
            </div>

            <div class="stat-card">
                <div class="stat-icon">📊</div>
                <div class="stat-info">
                    <h3>Активность</h3>
                    <div class="stat-value">${recentTransactions.size()}</div>
                    <div class="stat-label">последние операции</div>
                </div>
            </div>
        </div>

        <div class="dashboard-content">
            <div class="content-column main-column">
                <div class="section-card">
                    <div class="section-header">
                        <h2>Мои счета</h2>
                        <a href="${pageContext.request.contextPath}/accounts" class="btn btn-primary">
                            Управление счетами
                        </a>
                    </div>
                    <div class="accounts-list">
                        <c:forEach var="account" items="${accounts}">
                            <div class="account-item">
                                <div class="account-info">
                                    <h4 class="account-name">${account.name}</h4>
                                    <div class="account-details">
                                        <span class="account-currency">${account.currency}</span>
                                        <span class="account-initial">
                                            Начальный: <fmt:formatNumber value="${account.initialBalance}" type="currency" currencyCode="${account.currency}" />
                                        </span>
                                    </div>
                                </div>
                                <div class="account-balance">
                                    <fmt:formatNumber value="${transactionService.calculateAccountBalance(account.id)}" type="currency" currencyCode="${account.currency}" />
                                </div>
                            </div>
                        </c:forEach>
                        <c:if test="${empty accounts}">
                            <div class="empty-state">
                                <div class="empty-icon">🏦</div>
                                <p>У вас пока нет счетов</p>
                                <a href="${pageContext.request.contextPath}/accounts?action=create" class="btn btn-primary">
                                    Создать первый счет
                                </a>
                            </div>
                        </c:if>
                    </div>
                </div>

                <div class="section-card">
                    <div class="section-header">
                        <h2>Последние транзакции</h2>
                        <a href="${pageContext.request.contextPath}/transactions" class="btn btn-primary">
                            Все транзакции
                        </a>
                    </div>
                    <div class="transactions-list">
                        <c:forEach var="transaction" items="${recentTransactions}">
                            <%-- Безопасная обработка amount через функцию --%>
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

                            <div class="transaction-item">
                                <div class="transaction-main">
                                    <div class="transaction-description">
                                        <c:choose>
                                            <c:when test="${not empty transaction.description}">
                                                ${transaction.description}
                                            </c:when>
                                            <c:otherwise>
                                                <em>Без описания</em>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>
                                    <div class="transaction-date">
                                            ${transaction.transactionDate.toLocalDate().toString()} ${transaction.transactionDate.toLocalTime().toString()}
                                    </div>
                                </div>
                                <div class="transaction-amount ${isIncome ? 'income' : 'expense'}">
                                    <c:choose>
                                        <c:when test="${isIncome}">
                                            +<fmt:formatNumber value="${displayAmount}" type="currency" currencyCode="RUB" />
                                        </c:when>
                                        <c:otherwise>
                                            <fmt:formatNumber value="${displayAmount}" type="currency" currencyCode="RUB" />
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                            </div>
                        </c:forEach>
                        <c:if test="${empty recentTransactions}">
                            <div class="empty-state">
                                <div class="empty-icon">💸</div>
                                <p>Транзакций пока нет</p>
                                <a href="${pageContext.request.contextPath}/transactions?action=create" class="btn btn-primary">
                                    Добавить транзакцию
                                </a>
                            </div>
                        </c:if>
                    </div>
                </div>
            </div>

            <div class="content-column sidebar-column">
                <div class="section-card">
                    <div class="section-header">
                        <h2>Расходы по категориям</h2>
                        <span class="period-badge">Текущий месяц</span>
                    </div>
                    <div class="categories-stats">
                        <div class="categories-table">
                            <div class="table-header">
                                <span>Категория</span>
                                <span>Сумма расходов</span>
                            </div>
                            <c:forEach var="entry" items="${categorySpending}">
                                <c:set var="spendingValue" value="${entry.value}" />
                                <c:if test="${spendingValue != null && spendingValue.doubleValue() < 0}">
                                    <div class="table-row">
                                        <span class="category-name">${entry.key}</span>
                                        <span class="category-amount">
                                            <fmt:formatNumber value="${-spendingValue.doubleValue()}" type="currency" currencyCode="RUB" />
                                        </span>
                                    </div>
                                </c:if>
                            </c:forEach>
                        </div>
                        <c:if test="${empty categorySpending}">
                            <div class="empty-state">
                                <div class="empty-icon">📊</div>
                                <p>Нет данных о расходах</p>
                                <p class="text-muted">Добавьте транзакции, чтобы увидеть статистику</p>
                            </div>
                        </c:if>
                    </div>
                </div>

                <div class="section-card">
                    <h2>Быстрые действия</h2>
                    <div class="quick-actions">
                        <a href="${pageContext.request.contextPath}/transactions?action=create" class="quick-action">
                            <div class="action-icon">➕</div>
                            <span>Новая транзакция</span>
                        </a>
                        <a href="${pageContext.request.contextPath}/accounts?action=create" class="quick-action">
                            <div class="action-icon">🏦</div>
                            <span>Добавить счет</span>
                        </a>
                        <a href="${pageContext.request.contextPath}/categories" class="quick-action">
                            <div class="action-icon">📂</div>
                            <span>Категории</span>
                        </a>
                        <a href="${pageContext.request.contextPath}/reports" class="quick-action">
                            <div class="action-icon">📈</div>
                            <span>Отчеты</span>
                        </a>
                    </div>
                </div>

            </div>
        </div>
    </div>

    <script>
        setTimeout(function() {
            window.location.reload();
        }, 30000);
    </script>
</tag:layout>