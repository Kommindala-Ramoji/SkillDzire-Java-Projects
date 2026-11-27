<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Feedback Submitted - Student Feedback System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body class="centered-layout">
    <main class="card card-narrow" style="text-align: center;">
        <div class="checkmark-wrapper" aria-hidden="true">
            <svg class="checkmark-svg" viewBox="0 0 52 52">
                <circle class="checkmark-circle" cx="26" cy="26" r="24"/>
                <polyline class="checkmark-check" fill="none" points="15 27 23 35 38 18"/>
            </svg>
        </div>

        <header class="card-header" style="margin-bottom: 0.75rem;">
            <h1>Thank You!</h1>
            <p>Your feedback has been recorded successfully.</p>
        </header>

        <c:if test="${not empty submittedFeedback}">
            <div class="summary-box">
                <div class="summary-row">
                    <span class="summary-label">Student</span>
                    <span class="summary-value"><c:out value="${submittedFeedback.studentName}"/></span>
                </div>
                <div class="summary-row">
                    <span class="summary-label">Course</span>
                    <span class="summary-value"><c:out value="${submittedFeedback.course}"/></span>
                </div>
                <div class="summary-row">
                    <span class="summary-label">Category</span>
                    <span class="summary-value"><c:out value="${submittedFeedback.category}"/></span>
                </div>
                <div class="summary-row">
                    <span class="summary-label">Rating</span>
                    <span class="summary-value"><c:out value="${submittedFeedback.rating}"/> / 5 &#9733;</span>
                </div>
            </div>
        </c:if>

        <div class="action-group" style="margin-top: 1.5rem;">
            <a href="${pageContext.request.contextPath}/index.html" class="btn btn-primary">Submit Another</a>
            <a href="${pageContext.request.contextPath}/login.html" class="btn btn-secondary">Admin Portal</a>
        </div>
    </main>
</body>
</html>
