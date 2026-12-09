<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<t:pageTemplate pageTitle="Users">
    <h1>Users</h1>
    <form method="POST" action="${pageContext.request.contextPath}/Users">
        <c:if test="${pageContext.request.isUserInRole('WRITE_USERS')}">
            <a href="${pageContext.request.contextPath}/AddUser" class="btn btn-primary btn-lg mb-3">Add User</a>
        </c:if>
        <c:if test="${pageContext.request.isUserInRole('INVOICING')}">
            <button class="btn btn-secondary btn-lg mb-3" type="submit">Invoice</button>
        </c:if>

        <div class="container text-center">
            <div class="row fw-bold pb-2 border-bottom mb-3">
                <div class="col"></div>
                <div class="col">Username</div>
                <div class="col">Email</div>
                <c:if test="${pageContext.request.isUserInRole('WRITE_USERS')}">
                    <div class="col"></div>
                </c:if>
            </div>

            <c:forEach var="user" items="${users}">
                <div class="row align-items-center mb-2">
                    <div class="col">
                        <c:if test="${pageContext.request.isUserInRole('INVOICING')}">
                            <input type="checkbox" name="user_ids" value="${user.id}"/>
                        </c:if>
                    </div>
                    <div class="col">
                            ${user.username}
                    </div>
                    <div class="col">
                            ${user.email}
                    </div>
                    <c:if test="${pageContext.request.isUserInRole('WRITE_USERS')}">
                        <div class="col">
                            <a class="btn btn-secondary" href="${pageContext.request.contextPath}/EditUser?id=${user.id}">Edit User</a>
                        </div>
                    </c:if>
                </div>
            </c:forEach>
        </div>
    </form>

    <c:if test="${pageContext.request.isUserInRole('INVOICING') and not empty invoices}">
        <h2>Invoices</h2>
        <c:forEach var="username" items="${invoices}" varStatus="status">
            ${status.index + 1}. ${username}
            <br/>
        </c:forEach>
    </c:if>
</t:pageTemplate>