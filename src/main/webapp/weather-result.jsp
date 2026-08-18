<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Weather Result</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/style.css">
</head>
<body>
<div class="container">
<h1>Weather Result</h1>
<h2 class="city-name">${weather.city}</h2>
<p class="weather-date">${weather.date}</p>
<table class="weather-table">
    <tr>
        <th>Time</th>
        <th>Temperature</th>
    </tr>
    <c:forEach var="time" items="${weather.times}" varStatus="status">
        <tr>
        <td>${time}</td>
        <td>${weather.temperatures[status.index]}C</td>
        </tr>
    </c:forEach>
</table>
</div>
</body>
</html>