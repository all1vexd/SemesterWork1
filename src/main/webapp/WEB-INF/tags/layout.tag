<%@ tag description="Основной layout" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ attribute name="title" required="true" type="java.lang.String" %>
<%@ attribute name="additional" required="false" type="java.lang.String" %>
<%@ attribute name="additionalJs" required="false" type="java.lang.String" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${title} - Finance Manager</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <c:if test="${not empty additional}">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/${additional}">
    </c:if>

    <c:if test="${not empty additionalJs}">
        <script src="${pageContext.request.contextPath}/js/${additionalJs}"></script>
    </c:if>
</head>
<body>
<div class="container">
    <jsp:doBody/>
</div>



</body>
</html>