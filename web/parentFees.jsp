<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
<head>
    <title>Student Fees</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet"
      href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">


<style>
/* ===== PAGE BACKGROUND ===== */
body {
    background: linear-gradient(135deg, #eef2f7, #f9fbff);
    min-height: 100vh;
}

/* ===== GLASS CARD ===== */
.fee-wrapper {
    display: flex;
    justify-content: center;
    align-items: center;
    padding: 60px 15px;
}

.fee-card {
    width: 100%;
    max-width: 900px;
    padding: 45px;
    border-radius: 22px;
    background: rgba(255, 255, 255, 0.65);
    backdrop-filter: blur(14px);
    box-shadow: 0 25px 50px rgba(0, 0, 0, 0.08);
}

/* ===== SUCCESS CHECK ANIMATION ===== */
.checkmark {
    width: 90px;
    height: 90px;
    border-radius: 50%;
    display: block;
    stroke-width: 6;
    stroke: #28a745;
    stroke-miterlimit: 10;
    margin: 20px auto;
    box-shadow: inset 0px 0px 0px #28a745;
    animation: fill .4s ease-in-out .4s forwards,
               scale .3s ease-in-out .9s both;
}

.checkmark__circle {
    stroke-dasharray: 166;
    stroke-dashoffset: 166;
    stroke-width: 6;
    stroke-miterlimit: 10;
    stroke: #28a745;
    fill: none;
    animation: stroke 0.6s cubic-bezier(0.65, 0, 0.45, 1) forwards;
}

.checkmark__check {
    transform-origin: 50% 50%;
    stroke-dasharray: 48;
    stroke-dashoffset: 48;
    animation: stroke 0.3s cubic-bezier(0.65, 0, 0.45, 1) 0.6s forwards;
}

@keyframes stroke { 100% { stroke-dashoffset: 0; } }
@keyframes scale {
    0%,100% { transform: none; }
    50% { transform: scale3d(1.1,1.1,1); }
}
@keyframes fill {
    100% { box-shadow: inset 0px 0px 0px 30px #e9f7ef; }
}
.payment-option {
    cursor: pointer;
}

.payment-option div {
    cursor: pointer;
    transition: 0.3s ease;
    background: #fff;
}

.payment-option input:checked + div {
    border: 2px solid #198754;
    background: #f0fff6;
    transform: scale(1.03);
}

.payment-option img {
    filter: grayscale(10%);
    opacity: 0.9;
}
/* ===== FIX MODAL CLICK ISSUE ===== */
.modal {
    z-index: 1055 !important;
}

.modal-backdrop {
    z-index: 1050 !important;
}

.modal-content {
    pointer-events: auto !important;
}

body.modal-open {
    overflow: auto !important;
}
/* ===== FIX MODAL CLICK BLOCK ===== */
.modal {
    z-index: 3000 !important;
    pointer-events: auto !important;
}

.modal-backdrop {
    z-index: 2500 !important;
    pointer-events: none !important; /* 🔥 KEY FIX */
}

.modal-dialog,
.modal-content {
    pointer-events: auto !important;
}

.main-content {
    padding: 24px;
}

.nav-link {
    border-radius: 6px;
    margin-bottom: 4px;
}

.nav-link.active {
    background-color: #0d6efd;
    color: #fff !important;
}
.sidebar {
    width: 250px;
    min-height: 100vh;
    background: #ffffff;
    border-right: 1px solid #dee2e6;
}

.sidebar a {
    display: block;
    padding: 10px 15px;
    margin-bottom: 6px;
    border-radius: 8px;
    text-decoration: none;
    color: #333;
    font-weight: 500;
}

.sidebar a.active,
.sidebar a:hover {
    background-color: #0d6efd;
    color: #fff;
}

.content {
    flex-grow: 1;
    padding: 24px;
}




</style>

</head>
<body>
<div class="d-flex">

    <!-- ========== SIDEBAR ========== -->
    <div class="sidebar p-3">
    <h5 class="mb-4">PARENT</h5>

    <a href="ParentDashboard">Dashboard</a>

    <a href="ParentStudentProfile">Student Details</a>

    <a href="ViewParentNotifications">Notifications</a>

    <a href="ParentFees" class="active">Fees</a>

    <hr>
    <a href="Logout" class="text-danger">Logout</a>
</div>


<div class="container-fluid">

    <h2 class="text-center fw-bold mt-5 mb-4">Student Fees</h2>

    <!-- ❌ No Fee Record -->
    <c:if test="${fee == null}">
        <div class="alert alert-warning text-center w-75 mx-auto">
            ⚠ No fee record found for this student.
        </div>
    </c:if>

    <!-- ✅ Fee Exists -->
    <c:if test="${fee != null}">

        <!-- ✅ PAID -->
        <c:if test="${fee.status == 'PAID'}">
            <div class="fee-wrapper">
                <div class="fee-card text-center">

                    <!-- Animated Checkmark -->
                    <svg class="checkmark" viewBox="0 0 52 52">
                        <circle class="checkmark__circle" cx="26" cy="26" r="25"/>
                        <path class="checkmark__check" fill="none"
                              d="M14 27l7 7 16-16"/>
                    </svg>

                    <h3 class="fw-bold text-success mt-3">Payment Successful</h3>
                    <p class="text-muted mb-4">
                        Your fees have been paid successfully
                    </p>

                    <!-- DETAILS -->
                    <div class="mx-auto" style="max-width: 500px;">
                        <table class="table table-borderless align-middle mb-4">
                            <tr>
                                <th class="text-muted fw-normal">Academic Year</th>
                                <td class="fw-semibold text-end">
                                    ${fee.academicYear}
                                </td>
                            </tr>
                            <tr>
                                <th class="text-muted fw-normal">Total Amount</th>
                                <td class="fw-semibold text-end">
                                    ₹ ${fee.totalAmount}
                                </td>
                            </tr>
                            <tr>
                                <th class="text-muted fw-normal">Status</th>
                                <td class="text-end">
                                    <span class="badge bg-success px-3 py-2">
                                        PAID
                                    </span>
                                </td>
                            </tr>
                        </table>
                    </div>

                    <a href="ParentDashboard"
                       class="btn btn-primary px-5 rounded-pill">
                        ⬅ Back to Dashboard
                    </a>
                                <br><br>

<a href="ViewFeeReceipt?feeId=${fee.feeId}"
   class="btn btn-outline-success px-5 rounded-pill">
    🧾 View / Download Fee Receipt
</a>


                </div>
            </div>
        </c:if>

        <!-- ❌ NOT PAID -->
        <c:if test="${fee.status != 'PAID'}">
            <div class="fee-wrapper">
                <div class="fee-card">

                    <h4 class="fw-bold mb-4 text-center">Fee Payment</h4>

                    <table class="table table-borderless mb-4">
                        <tr>
                            <th>Academic Year</th>
                            <td class="text-end">${fee.academicYear}</td>
                        </tr>
                        <tr>
                            <th>Total Fees</th>
                            <td class="text-end">₹ ${fee.totalAmount}</td>
                        </tr>
                        <tr>
                            <th>Status</th>
                            <td class="text-end">
                                <span class="badge bg-danger px-3 py-2">
                                    PENDING
                                </span>
                            </td>
                        </tr>
                    </table>

                    <form action="PayFees" method="post">
                        <input type="hidden" name="feeId" value="${fee.feeId}">

     <label class="form-label fw-semibold mb-3">
    Choose Payment Method
</label>

<div class="row g-3 mb-4">

    <!-- UPI -->
    <div class="col-md-4">
        <label class="payment-option w-100">
            <input type="radio" name="paymentMode" value="UPI" hidden required>
            <div class="border rounded-4 p-3 text-center h-100">
                <div class="d-flex justify-content-center gap-2 mb-2">
                    <img src="${pageContext.request.contextPath}/assets/payments/gpay.png" height="28">
                    <img src="${pageContext.request.contextPath}/assets/payments/phonepe.png" height="28">
                    <img src="${pageContext.request.contextPath}/assets/payments/paytm.png" height="28">
                </div>
                <div class="fw-semibold">UPI</div>
                <small class="text-muted">Scan & Pay</small>
            </div>
        </label>
    </div>

    <!-- CARD -->
    <div class="col-md-4">
        <label class="payment-option w-100">
            <input type="radio" name="paymentMode" value="CARD" hidden>
            <div class="border rounded-4 p-3 text-center h-100">
                <img src="${pageContext.request.contextPath}/assets/payments/cardpayment.png" height="34" class="mb-2">
                <div class="fw-semibold">Card</div>
                <small class="text-muted">Debit / Credit</small>
            </div>
        </label>
    </div>

    <!-- NET BANKING -->
    <div class="col-md-4">
        <label class="payment-option w-100">
            <input type="radio" name="paymentMode" value="NETBANKING" hidden>
            <div class="border rounded-4 p-3 text-center h-100">
                <i class="fa-solid fa-building-columns fa-2x text-warning mb-2"></i>
                <div class="fw-semibold">Net Banking</div>
                <small class="text-muted">All Banks</small>
            </div>
        </label>
    </div>
    
</div>
                <!-- CARD DETAILS (Hidden by default) -->
<div id="cardDetails" class="mt-4 d-none">

    <h6 class="fw-bold mb-3">Card Details</h6>

    <div class="row g-3">
        <div class="col-md-12">
            <label class="form-label">Card Number</label>
            <input type="text"
                   class="form-control"
                   placeholder="1234 5678 9012 3456"
                   maxlength="19">
        </div>

        <div class="col-md-6">
            <label class="form-label">Expiry Date</label>
            <input type="text"
                   class="form-control"
                   placeholder="MM / YY"
                   maxlength="5">
        </div>

        <div class="col-md-6">
            <label class="form-label">CVV</label>
            <input type="password"
                   class="form-control"
                   placeholder="***"
                   maxlength="3">
        </div>

        <div class="col-md-12">
            <label class="form-label">Card Holder Name</label>
            <input type="text"
                   class="form-control"
                   placeholder="Name on Card">
        </div>
    </div>

</div>



                        <button type="button"
        class="btn btn-success w-100 py-2"
        onclick="handlePayment()">
    Pay Now
</button>
        
                    </form>
                                <!-- UPI QR MODAL -->
<div class="modal fade" id="upiModal" tabindex="-1">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content rounded-4">

            <div class="modal-header">
                <h5 class="modal-title fw-bold">Scan & Pay via UPI</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
            </div>

            <div class="modal-body text-center">

                <img src="${pageContext.request.contextPath}/assets/payments/upi-qr.png"
                     style="max-width:220px" class="mb-3">

                <p class="fw-semibold">Scan using UPI Apps</p>

                <div class="d-flex justify-content-center gap-3 mb-3">
                    <img src="${pageContext.request.contextPath}/assets/payments/gpay.png" height="30">
                    <img src="${pageContext.request.contextPath}/assets/payments/phonepe.png" height="30">
                    <img src="${pageContext.request.contextPath}/assets/payments/paytm.png" height="30">
                </div>

                <p class="text-muted">
                    Amount: <b>₹ ${fee.totalAmount}</b>
                </p>

            </div>

            <div class="modal-footer">
                <button class="btn btn-outline-secondary"
                        data-bs-dismiss="modal">
                    Cancel
                </button>

                <button class="btn btn-success"
                        onclick="submitPayment()">
                    I Have Paid
                </button>
            </div>

        </div>
    </div>
</div>

                </div>
            </div>
        </c:if>

    </c:if>

</div>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

<script>
function handlePayment() {

    const selected = document.querySelector(
        "input[name='paymentMode']:checked"
    );

    if (!selected) {
        alert("Please select a payment method");
        return;
    }

    // 🔵 CARD PAYMENT
    if (selected.value === "CARD") {

        // show card fields
        document.getElementById("cardDetails").classList.remove("d-none");

        // validate card inputs
        const cardNumber = document.querySelector("input[placeholder='1234 5678 9012 3456']").value.trim();
        const expiry     = document.querySelector("input[placeholder='MM / YY']").value.trim();
        const cvv        = document.querySelector("input[placeholder='***']").value.trim();
        const holder     = document.querySelector("input[placeholder='Name on Card']").value.trim();

        if (!cardNumber || !expiry || !cvv || !holder) {
            alert("Please fill all card details");
            return;
        }

        // ✅ submit after validation
        document.querySelector("form[action='PayFees']").submit();
        return;
    }

    // 🟢 UPI PAYMENT
    if (selected.value === "UPI") {
        const modal = new bootstrap.Modal(
            document.getElementById("upiModal")
        );
        modal.show();
        return;
    }

    // 🟡 NET BANKING
    document.querySelector("form[action='PayFees']").submit();
}
</script>

<script>
document.querySelectorAll("input[name='paymentMode']").forEach(radio => {
    radio.addEventListener("change", () => {
        if (radio.value === "CARD") {
            document.getElementById("cardDetails").classList.remove("d-none");
        } else {
            document.getElementById("cardDetails").classList.add("d-none");
        }
    });
});
</script>
<script>
function submitPayment() {

    // Ensure UPI is selected
    const upiRadio = document.querySelector(
        "input[name='paymentMode'][value='UPI']"
    );
    upiRadio.checked = true;

    // Optional: close modal cleanly
    const modalEl = document.getElementById("upiModal");
    const modal = bootstrap.Modal.getInstance(modalEl);
    if (modal) {
        modal.hide();
    }

    // Disable button to prevent double click
    event.target.disabled = true;
    event.target.innerText = "Processing...";

    // Submit form
    document.querySelector("form[action='PayFees']").submit();
}
</script>




</body>
</html>
