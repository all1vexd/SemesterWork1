<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="tag" tagdir="/WEB-INF/tags" %>

<tag:layout title="Категории" additional="categories.css">
    <div class="categories-container">
        <h1>📂 Управление категориями</h1>

        <c:if test="${not empty success}">
            <div class="success-message">${success}</div>
        </c:if>

        <c:if test="${not empty error}">
            <div class="error-message">${error}</div>
        </c:if>

        <div class="create-section">
            <h2>➕ Новая категория</h2>
            <form action="${pageContext.request.contextPath}/categories" method="POST" class="category-form">
                <input type="hidden" name="action" value="create">

                <div class="form-row">
                    <div class="form-group">
                        <label for="name">Название категории</label>
                        <input type="text"
                               id="name"
                               name="name"
                               required
                               placeholder="Например: Продукты, Зарплата...">
                    </div>

                    <div class="form-group">
                        <label for="type">Тип категории</label>
                        <select id="type"
                                name="type"
                                required>
                            <option value="">Выберите тип</option>
                            <option value="INCOME">💰 Доход</option>
                            <option value="EXPENSE">💸 Расход</option>
                        </select>
                    </div>
                </div>

                <button type="submit" class="btn btn-primary">Создать категорию</button>
            </form>
        </div>

        <div class="categories-lists">
            <div class="categories-section">
                <h2>💰 Категории доходов</h2>

                <c:if test="${empty incomeCategories}">
                    <div class="empty-state">
                        <p>Нет категорий доходов</p>
                        <p class="text-muted">Создайте категорию для учета доходов</p>
                    </div>
                </c:if>

                <c:if test="${not empty incomeCategories}">
                    <div class="categories-grid">
                        <c:forEach var="category" items="${incomeCategories}">
                            <div class="category-card income-category">
                                <div class="category-info">
                                    <h3>${category.name}</h3>
                                    <span class="category-type">💰 Доход</span>
                                </div>
                                <div class="category-actions">
                                    <form action="${pageContext.request.contextPath}/categories" method="POST"
                                          onsubmit="return confirm('Удалить категорию ${category.name}?')">
                                    <input type="hidden"
                                           name="action"
                                           value="delete">
                                    <input type="hidden"
                                           name="categoryId"
                                           value="${category.id}">
                                    <button type="submit" class="btn-delete" title="Удалить категорию">🗑️</button>
                                    </form>
                                </div>
                            </div>
                        </c:forEach>
                    </div>
                </c:if>
            </div>

            <div class="categories-section">
                <h2>💸 Категории расходов</h2>

                <c:if test="${empty expenseCategories}">
                    <div class="empty-state">
                        <p>Нет категорий расходов</p>
                        <p class="text-muted">Создайте категорию для учета расходов</p>
                    </div>
                </c:if>

                <c:if test="${not empty expenseCategories}">
                    <div class="categories-grid">
                        <c:forEach var="category" items="${expenseCategories}">
                            <div class="category-card expense-category">
                                <div class="category-info">
                                    <h3>${category.name}</h3>
                                    <span class="category-type">💸 Расход</span>
                                </div>
                                <div class="category-actions">
                                    <form action="${pageContext.request.contextPath}/categories" method="POST"
                                          onsubmit="return confirm('Удалить категорию ${category.name}?')">
                                    <input type="hidden" name="action" value="delete">
                                    <input type="hidden" name="categoryId" value="${category.id}">
                                    <button type="submit" class="btn-delete" title="Удалить категорию">🗑️</button>
                                    </form>
                                </div>
                            </div>
                        </c:forEach>
                    </div>
                </c:if>
            </div>
        </div>

        <div class="actions">
            <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-outline">← На главную</a>
        </div>
    </div>
</tag:layout>