<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <title>Teacher Profile | Attendance System</title>
    
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    
    <style>
        body {
            background-color: #f8f9fa; /* Light gray background */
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
            background-color: #007bff; /* Primary blue color */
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
            color: #495057; /* Darker text for labels */
        }
    </style>
</head>
<body>

    <div class="container profile-container">
        <div class="row justify-content-center">
            <div class="col-md-8 col-lg-6">
                
                <div class="card profile-card">
                    
                    <div class="profile-header">
                        <h4> Teacher Profile</h4>
                        <p class="mb-0 fs-5"><%= request.getAttribute("fullName") %></p>
                    </div>

                    <div class="card-body p-4">
                        
                        <div class="row detail-row">
                            <div class="col-sm-5 detail-label">Teacher ID:</div>
                            <div class="col-sm-7">
                                <span class="badge bg-primary fs-6"><%= request.getAttribute("teacherId") %></span>
                            </div>
                        </div>

                        <div class="row detail-row">
                            <div class="col-sm-5 detail-label">Full Name:</div>
                            <div class="col-sm-7"><%= request.getAttribute("fullName") %></div>
                        </div>

                        <div class="row detail-row">
                            <div class="col-sm-5 detail-label">Username:</div>
                            <div class="col-sm-7"><%= request.getAttribute("username") %></div>
                        </div>

                        <div class="row detail-row">
                            <div class="col-sm-5 detail-label">Email Address:</div>
                            <div class="col-sm-7"><%= request.getAttribute("email") %></div>
                        </div>
                        
                        <div class="row detail-row">
                            <div class="col-sm-5 detail-label">Role in System:</div>
                            <div class="col-sm-7"><span class="text-success fw-bold">TEACHER</span></div>
                        </div>
                        
                        <div class="mt-4 text-center">
                            <a href="EditTeacherProfile" class="btn btn-warning me-2"> Edit Profile</a>
                            
                            <a href="TeacherDashboard" class="btn btn-secondary">Go to Dashboard</a>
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
</body>
</html>