<%@page contentType="text/html" pageEncoding="UTF-8"%>

<!DOCTYPE html>
<html>
<head>
    <title>Railway Concession</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">

<div class="container mt-5">
    <div class="card p-4">
        <h4 class="mb-3">Apply for Railway Concession</h4>

        <form method="post" action="ApplyRailwayConcessionServlet">

            <div class="mb-3">
                <label>From Station</label>
                <input type="text" name="fromStation" class="form-control" required>
            </div>

            <div class="mb-3">
                <label>To Station</label>
                <input type="text" name="toStation" class="form-control" required>
            </div>

            <div class="mb-3">
                <label>Duration</label>
                <select name="duration" class="form-control" required>
                    <option value="Monthly">Monthly</option>
                    <option value="Quarterly">Quarterly</option>
                </select>
            </div>

            <button type="submit" class="btn btn-success">
                Submit Request
            </button>

            <a href="student.jsp?section=services" class="btn btn-secondary ms-2">
                Cancel
            </a>

        </form>
    </div>
</div>

</body>
</html>
