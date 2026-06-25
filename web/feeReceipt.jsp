<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page isELIgnored="false" %>

<!DOCTYPE html>
<html>
<head>
    <title>Fee Receipt</title>

    <style>
        body {
            background: #f4f6f9;
            font-family: "Segoe UI", Arial, sans-serif;
        }

        .receipt-container {
            max-width: 800px;
            margin: 40px auto;
            background: #ffffff;
            padding: 40px;
            border-radius: 10px;
            box-shadow: 0 8px 20px rgba(0,0,0,0.12);
        }

        /* HEADER */
        .receipt-header {
            text-align: center;
            border-bottom: 2px solid #0d6efd;
            padding-bottom: 15px;
            margin-bottom: 25px;
        }

        .receipt-header h2 {
            margin: 0;
            color: #0d6efd;
            font-weight: 700;
        }

        .receipt-header p {
            margin: 5px 0 0;
            font-size: 15px;
            color: #333;
        }

        /* INFO TABLE */
        .info-table {
            width: 100%;
            border-collapse: collapse;
            margin-bottom: 30px;
        }

        .info-table th {
            width: 35%;
            text-align: left;
            padding: 8px 5px;
            color: #555;
            font-weight: 600;
        }

        .info-table td {
            padding: 8px 5px;
            font-weight: 600;
            color: #000;
        }

        /* AMOUNT TABLE */
        .amount-table {
            width: 100%;
            border-collapse: collapse;
            margin-top: 10px;
        }

        .amount-table th,
        .amount-table td {
            border: 1px solid #ccc;
            padding: 10px;
        }

        .amount-table th {
            background: #f1f5ff;
            font-weight: 700;
            text-align: left;
        }

        .amount-table td.amount {
            text-align: right;
        }

        .total-row td {
            font-weight: bold;
            font-size: 16px;
        }

        /* STATUS */
        .status {
            margin-top: 25px;
            text-align: center;
            font-weight: 600;
            color: #198754;
            font-size: 16px;
        }

        /* ACTIONS */
        .actions {
            text-align: center;
            margin-top: 30px;
        }

        .actions button,
        .actions a {
            padding: 8px 18px;
            margin: 0 5px;
            font-size: 14px;
            text-decoration: none;
            border-radius: 4px;
            border: 1px solid #0d6efd;
            color: #0d6efd;
            background: #fff;
            cursor: pointer;
        }

        .actions a {
            border-color: #6c757d;
            color: #6c757d;
        }

        .receipt-footer {
            margin-top: 30px;
            text-align: center;
            font-size: 13px;
            color: #777;
        }

        @media print {
            .no-print {
                display: none;
            }
            body {
                background: #fff;
            }
        }
    </style>
</head>

<body>

<div class="receipt-container">

    <!-- HEADER -->
    <div class="receipt-header">
        <h2>ABC COLLEGE OF ENGINEERING</h2>
        <p>Official Fee Receipt</p>
    </div>

    <!-- STUDENT DETAILS -->
    <table class="info-table">
        <tr>
            <th>Student Name</th>
            <td>${receipt.studentName}</td>
        </tr>
        <tr>
            <th>Roll Number</th>
            <td>${receipt.rollNo}</td>
        </tr>
        <tr>
            <th>Class</th>
            <td>${receipt.className}</td>
        </tr>
        <tr>
            <th>Division</th>
            <td>${receipt.divisionName}</td>
        </tr>
        <tr>
            <th>Academic Year</th>
            <td>${receipt.academicYear}</td>
        </tr>
        <tr>
            <th>Receipt Number</th>
            <td><strong>${receipt.receiptNo}</strong></td>
        </tr>
        <tr>
            <th>Payment Date</th>
            <td>${receipt.paymentDate}</td>
        </tr>
    </table>

    <!-- FEE BREAKDOWN -->
    <h3 style="color:#0d6efd; margin-bottom:10px;">Fee Breakdown</h3>

    <table class="amount-table">
        <thead>
            <tr>
                <th>Description</th>
                <th style="text-align:right;">Amount (₹)</th>
            </tr>
        </thead>
        <tbody>
            <tr>
                <td>Tuition Fees</td>
                <td class="amount">${receipt.tuitionFee}</td>
            </tr>
            <tr>
                <td>Library Fees</td>
                <td class="amount">${receipt.libraryFee}</td>
            </tr>
            <tr>
                <td>Laboratory Fees</td>
                <td class="amount">${receipt.labFee}</td>
            </tr>
            <tr>
                <td>Examination Fees</td>
                <td class="amount">${receipt.examFee}</td>
            </tr>
            <tr class="total-row">
                <td>Total Paid</td>
                <td class="amount">₹ ${receipt.totalAmount}</td>
            </tr>
        </tbody>
    </table>

    <!-- STATUS -->
    <div class="status">
        ✔ Payment Successful
    </div>

    <!-- ACTION BUTTONS -->
    <div class="actions no-print">
        <button onclick="window.print()">🖨 Print / Download</button>
        <a href="ParentFees">⬅ Back</a>
    </div>

    <!-- FOOTER -->
    <div class="receipt-footer">
        This is a system generated receipt. No signature required.
    </div>

</div>

</body>
</html>
