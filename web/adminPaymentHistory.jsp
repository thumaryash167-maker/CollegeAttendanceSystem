<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<%
    // 🔐 SECURITY
    if (session.getAttribute("role") == null ||
        !"ADMIN".equals(session.getAttribute("role"))) {
        response.sendRedirect("login.html");
        return;
    }

    String activePage = "payments";
%>

<!DOCTYPE html>
<html>
<head>
    <title>Payment History | Admin</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="css/style.css" rel="stylesheet">
</head>

<body>

<div class="d-flex">

    <!-- ========== ADMIN SIDEBAR (SAME AS OTHER PAGES) ========== -->
    <div class="sidebar p-3">
        <h3 class="mb-4 text-center text-uppercase">ADMIN PANEL</h3>

        <ul class="nav nav-pills flex-column gap-2">
            <li class="nav-item">
                <a href="admin.jsp" class="nav-link">Dashboard</a>
            </li>

            <li class="nav-item">
                <a href="ViewUsers" class="nav-link">Manage Users</a>
            </li>

            <li class="nav-item">
                <a href="AssignStudentClass" class="nav-link">
                    Assign Student Class
                </a>
            </li>

            <li class="nav-item">
                <a href="ViewConcessionRequests" class="nav-link">
                    Railway Concession Requests
                </a>
            </li>
            
            <li class="nav-item">
                <a href="AdminPaymentHistory"
                   class="nav-link active">
                    Payment History
                </a>
            </li>

            <li class="nav-item mt-3">
                <a href="#" onclick="logout()" class="nav-link text-danger">
                    Logout
                </a>
            </li>
        </ul>
    </div>

    <!-- ========== MAIN CONTENT ========== -->
    <div class="main-content flex-grow-1 p-4 p-md-5">

        <!-- HEADER -->
        <div class="d-flex justify-content-between align-items-center mb-4 border-bottom pb-2">
            <h2 class="mb-0">Student Fee Payment History</h2>
            <span>Welcome, <strong>Admin</strong></span>
        </div>

        <!-- CARD -->
        <div class="card shadow-sm p-4">

            <div class="table-responsive">
                <table class="table table-bordered table-hover align-middle">

                    <thead class="table-dark text-center">
                        <tr>
                            <th>Student Name</th>
                            <th>Roll No</th>
                            <th>Class</th>
                            <th>Division</th>
                            <th>Academic Year</th>
                            <th>Amount</th>
                            <th>Payment Mode</th>
                            <th>Status</th>
                            <th>Receipt No</th>
                            <th>Email Status</th>
                            <th>Paid Date</th>
                        </tr>
                    </thead>

                    <tbody>
                        <c:forEach items="${payments}" var="p">
                            <tr>
                                <td>${p.studentName}</td>
                                <td class="text-center">${p.rollNo}</td>
                                <td class="text-center">${p.className}</td>
                                <td class="text-center">${p.divisionName}</td>
                                <td class="text-center">${p.academicYear}</td>
                                <td class="text-end fw-semibold">
                                    ₹ ${p.totalAmount}
                                </td>
<td class="text-center align-middle">
    <c:choose>
        <c:when test="${not empty p.paymentMode}">
            <span class="badge bg-info px-3 py-2">
                ${p.paymentMode}
            </span>
        </c:when>
        <c:otherwise>
            <span class="text-muted">-</span>
        </c:otherwise>
    </c:choose>
</td>




                                <td class="text-center">
                                    <c:choose>
                                        <c:when test="${p.status == 'PAID'}">
                                            <span class="badge bg-success px-3 py-2">
                                                PAID
                                            </span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge bg-danger px-3 py-2">
                                                PENDING
                                            </span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>

                                <td class="text-center">
                                    <c:if test="${p.receiptNo != null}">
                                        ${p.receiptNo}
                                    </c:if>
                                    <c:if test="${p.receiptNo == null}">
                                        -
                                    </c:if>
                                </td>
                                <td>
                                <c:choose>
  <c:when test="${row.email_sent == 1}">
    <span class="badge badge-success">SENT</span>
  </c:when>
  <c:otherwise>
    <span class="badge badge-warning">FAILED</span>
  </c:otherwise>
</c:choose>
                                </td>


                                <td class="text-center">
                                    <c:if test="${p.paidOn != null}">
                                        ${p.paidOn}
                                    </c:if>
                                    <c:if test="${p.paidOn == null}">
                                        -
                                    </c:if>
                                </td>
                            </tr>
                        </c:forEach>

                        <c:if test="${empty payments}">
                            <tr>
                                <td colspan="9" class="text-center text-muted py-4">
                                    No payment records found
                                </td>
                            </tr>
                        </c:if>

                    </tbody>
                </table>
            </div>

        </div>
    </div>
</div>

<!-- ========== JS ========== -->
<script>
function logout(){
    fetch('Logout', {method:'POST'})
        .then(() => window.location.href = "login.html");
}
</script>

</body>
</html>
