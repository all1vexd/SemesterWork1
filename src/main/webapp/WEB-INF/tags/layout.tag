<%@ tag description="basic layout" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ attribute name="title" required="true" type="java.lang.String" rtexprvalue="true" %>
<%@ attribute name="additional" required="false" type="java.lang.String" rtexprvalue="true" %>
<%@ attribute name="additionalJs" required="false" type="java.lang.String" rtexprvalue="true" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${title}</title>
    <link rel="stylesheet" type="text/css" href="/css/main.css">
    <c:if test="${not empty additional}">
        <link rel="stylesheet" type="text/css" href="/css/${additional}">
    </c:if>
    <c:if test="${not empty additionalJs}">
        <script src="$/js/${additionalJs}"></script>
    </c:if>
</head>
<body class="body">
<div class="main-container">
    <jsp:doBody/>
</div>
</body>
</html>