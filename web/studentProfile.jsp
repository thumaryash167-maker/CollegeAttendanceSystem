<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <title>Student Profile | Attendance System</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">

    <style>
        body {
            background-color: #f8f9fa;
        }
        .profile-container {
            margin-top: 50px;
        }
        .profile-card {
            border: none;
            border-radius: 1rem;
            box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
        }
        .profile-header {
            background-color: #007bff;
            color: white;
            border-top-left-radius: 1rem;
            border-top-right-radius: 1rem;
            padding: 20px;
            text-align: center;
        }
        .profile-header h4 {
            margin-bottom: 0;
        }
        .detail-row {
            padding: 10px 0;
            border-bottom: 1px solid #eee;
        }
        .detail-label {
            font-weight: 600;
            color: #495057;
        }
        .profile-photo-container {
    display: flex;
    justify-content: center;
    margin: 20px 0 30px;
}
.photo-wrapper {
    position: relative;
    width: 140px;
    height: 140px;
}

.profile-photo {
    width: 100%;
    height: 100%;
    border-radius: 50%;
    object-fit: cover;
    border: 4px solid #0d6efd;
    box-shadow: 0 4px 10px rgba(0,0,0,0.15);
    transition: transform 0.3s ease;
}

/* Camera icon overlay */
.camera-overlay {
    position: absolute;
    bottom: 8px;
    right: 8px;
    width: 36px;
    height: 36px;
    background: #0d6efd;
    color: white;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    opacity: 0;
    transition: opacity 0.3s ease;
}

.photo-wrapper:hover .profile-photo {
    transform: scale(1.05);
}

.photo-wrapper:hover .camera-overlay {
    opacity: 1;
}

    </style>
</head>

<body>

<div class="container profile-container">
    <div class="row justify-content-center">
        <div class="col-md-8 col-lg-6">

            <div class="card profile-card">

                <!-- HEADER -->
                <div class="profile-header">
                    <h4>Student Profile</h4>
                    <p class="mb-0 fs-5">${studentName}</p>
                </div>

                <!-- BODY -->
                <div class="card-body p-4">
                    
                    <!-- PROFILE PHOTO (CENTERED LEFT ONE) -->
<div class="d-flex justify-content-center mb-4">

    <div class="photo-wrapper">
        <img src="${pageContext.request.contextPath}/uploads/profile/student_${sessionScope.studentId}.jpg"
             onerror="this.src='${pageContext.request.contextPath}/uploads/profile/default.png'"
             class="profile-photo"
             id="profilePhotoPreview">

        <!-- Camera overlay -->
        <label class="camera-overlay">
            📷
            <input type="file"
                   hidden
                   accept="image/*"
                   onchange="previewProfilePhoto(event)">
        </label>
    </div>

</div>


                    <div class="row detail-row">
                        <div class="col-sm-5 detail-label">Student ID:</div>
                        <div class="col-sm-7">
                            <span class="badge bg-primary fs-6">${studentId}</span>
                        </div>
                    </div>

                    <div class="row detail-row">
                        <div class="col-sm-5 detail-label">Student Name:</div>
                        <div class="col-sm-7">${studentName}</div>
                    </div>

                    <div class="row detail-row">
                        <div class="col-sm-5 detail-label">Roll No:</div>
                        <div class="col-sm-7">${rollNo}</div>
                    </div>

                    <div class="row detail-row">
                        <div class="col-sm-5 detail-label">Username:</div>
                        <div class="col-sm-7">${username}</div>
                    </div>

                    <div class="row detail-row">
                        <div class="col-sm-5 detail-label">Email Address:</div>
                        <div class="col-sm-7">${email}</div>
                    </div>

                    <div class="row detail-row">
                        <div class="col-sm-5 detail-label">Role in System:</div>
                        <div class="col-sm-7">
                            <span class="text-success fw-bold">STUDENT</span>
                        </div>
                    </div>

                    <!-- BUTTONS -->
                    <div class="mt-4 text-center">
                        <a href="EditStudentProfile" class="btn btn-warning me-2">Edit Profile</a>
                        <a href="ViewStudentDashboard" class="btn btn-secondary">Go to Dashboard</a>
                    </div>

                </div>
            </div>

            <div class="text-center mt-3 text-muted">
                <small>All data displayed here is retrieved from the database.</small>
            </div>

        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script>
function previewProfilePhoto(event) {
    const reader = new FileReader();
    reader.onload = function () {
        document.getElementById('profilePhotoPreview').src = reader.result;
    };
    reader.readAsDataURL(event.target.files[0]);
}
</script>

</body>
</html>