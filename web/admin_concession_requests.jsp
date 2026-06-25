<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

<!DOCTYPE html>
<html>
<head>
    <title>Admin | Railway Concession Requests</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="p-4">

<h3>Pending Railway Concession Requests</h3>

<table class="table table-bordered table-striped mt-3">
    <thead class="table-dark">
        <tr>
            <th>Student</th>
            <th>From</th>
            <th>To</th>
            <th>Duration</th>
            <th>Status</th>
            <th>Action</th>
        </tr>
    </thead>

    <tbody>
<c:choose>
    <c:when test="${not empty requests}">
        <c:forEach var="r" items="${requests}">
            <tr>
                <td>${r.student_id}</td>
                <td>${r.from_station}</td>
                <td>${r.to_station}</td>
                <td>${r.duration}</td>
                <td>${r.status}</td>
                <td>
                    <form action="ApproveConcessionServlet" method="post">
                        <input type="hidden" name="concessionId"
                               value="${r.concession_id}">
                        <button class="btn btn-success btn-sm">Approve</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
    </c:when>

    <c:otherwise>
        <tr>
            <td colspan="6" class="text-center">No pending requests</td>
        </tr>
    </c:otherwise>
</c:choose>

</tbody>

</table>

</body>
</html>
