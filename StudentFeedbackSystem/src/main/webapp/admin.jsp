<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:if test="${empty requestScope.feedbackLoaded}">
    <c:redirect url="/admin/feedback"/>
</c:if>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Admin Dashboard - Student Feedback System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <main class="dashboard-container">
        <header class="dashboard-header">
            <div class="dashboard-title">
                <h1>Feedback Dashboard</h1>
                <p>Review, search, and filter student course evaluations</p>
            </div>
            <div class="header-actions">
                <span class="admin-chip">Signed in as <c:out value="${sessionScope.adminUser}"/></span>
                <a href="${pageContext.request.contextPath}/logout" class="btn btn-danger-outline">Logout</a>
            </div>
        </header>

        <section class="stats-grid" aria-label="Summary Metrics">
            <div class="stat-card">
                <div class="stat-label">Matching Submissions</div>
                <div class="stat-value"><c:out value="${totalCount}"/></div>
            </div>
            <div class="stat-card">
                <div class="stat-label">Average Rating</div>
                <div class="stat-value">
                    <fmt:formatNumber value="${averageRating}" maxFractionDigits="2" minFractionDigits="1"/> / 5 &#9733;
                </div>
            </div>
            <div class="stat-card">
                <div class="stat-label">5-Star Reviews</div>
                <div class="stat-value"><c:out value="${fiveStarCount}"/></div>
            </div>
        </section>

        <c:if test="${not empty dashboardError}">
            <div class="alert alert-error visible" role="alert">
                <c:out value="${dashboardError}"/>
            </div>
        </c:if>

        <form class="filter-bar" action="${pageContext.request.contextPath}/admin/feedback" method="get">
            <input type="text" name="q" value="<c:out value='${searchQuery}'/>"
                   placeholder="Search by student, email, course, or keyword..."
                   aria-label="Search feedback">

            <select name="category" aria-label="Filter by category">
                <option value="">All Categories</option>
                <option value="Course Content" ${selectedCategory == 'Course Content' ? 'selected' : ''}>Course Content</option>
                <option value="Instructor" ${selectedCategory == 'Instructor' ? 'selected' : ''}>Instructor</option>
                <option value="Lab & Resources" ${selectedCategory == 'Lab & Resources' ? 'selected' : ''}>Lab &amp; Resources</option>
                <option value="Platform & Support" ${selectedCategory == 'Platform & Support' ? 'selected' : ''}>Platform &amp; Support</option>
                <option value="Overall Experience" ${selectedCategory == 'Overall Experience' ? 'selected' : ''}>Overall Experience</option>
            </select>

            <select name="rating" aria-label="Filter by rating">
                <option value="">All Ratings</option>
                <option value="5" ${selectedRating == '5' ? 'selected' : ''}>5 Stars</option>
                <option value="4" ${selectedRating == '4' ? 'selected' : ''}>4 Stars</option>
                <option value="3" ${selectedRating == '3' ? 'selected' : ''}>3 Stars</option>
                <option value="2" ${selectedRating == '2' ? 'selected' : ''}>2 Stars</option>
                <option value="1" ${selectedRating == '1' ? 'selected' : ''}>1 Star</option>
            </select>

            <button type="submit" class="btn btn-primary btn-sm">Filter</button>
            <a href="${pageContext.request.contextPath}/admin/feedback" class="btn btn-secondary btn-sm">Reset</a>
        </form>

        <div class="table-wrapper">
            <c:choose>
                <c:when test="${empty feedbackList}">
                    <div class="empty-state">
                        <h3>No feedback records found</h3>
                        <p>Try clearing your filters or check back after students submit responses.</p>
                    </div>
                </c:when>
                <c:otherwise>
                    <table class="feedback-table">
                        <thead>
                            <tr>
                                <th>#</th>
                                <th>Student</th>
                                <th>Course</th>
                                <th>Category</th>
                                <th>Rating</th>
                                <th>Comments</th>
                                <th>Submitted</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="item" items="${feedbackList}">
                                <tr>
                                    <td><c:out value="${item.id}"/></td>
                                    <td>
                                        <div class="student-name"><c:out value="${item.studentName}"/></div>
                                        <div class="student-email"><c:out value="${item.email}"/></div>
                                    </td>
                                    <td><c:out value="${item.course}"/></td>
                                    <td><span class="category-tag"><c:out value="${item.category}"/></span></td>
                                    <td><span class="rating-badge"><c:out value="${item.rating}"/> &#9733;</span></td>
                                    <td class="comment-cell"><c:out value="${item.comments}"/></td>
                                    <td class="timestamp-cell">
                                        <fmt:formatDate value="${item.submittedAt}" pattern="dd MMM yyyy, HH:mm"/>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </c:otherwise>
            </c:choose>
        </div>
    </main>
</body>
</html>
