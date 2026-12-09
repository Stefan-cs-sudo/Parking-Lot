<%--
  Created by IntelliJ IDEA.
  User: Stefan
  Date: 11/18/2026
  Time: 11:58 AM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<t:pageTemplate pageTitle="Add Car">
    <h1>Add Car</h1>
    <form class="needs-validation" novalidate method="POST" action="${pageContext.request.contextPath}/AddCar">

        <div class="row">
            <div class="col-md-6 mb-3">
                <label for="license_plate">License plate</label>
                <input type="text" class="form-control" id="license_plate" name="license_plate" placeholder="SB01XHA" value="" required>
                <div class="invalid-feedback">License plate is required.</div>
            </div>
        </div>

        <div class="row">
            <div class="col-md-6 mb-3">
                <label for="parking_spot">Parking Spot</label>
                <input type="text" class="form-control" id="parking_spot" name="parking_spot" placeholder="10" value="" required>
                <div class="invalid-feedback">Parking spot is required.</div>
            </div>
        </div>

        <div class="row">
            <div class="col-md-6 mb-3">
                <label for="owner_id">Owner</label>
                <select class="custom-select d-block w-100 form-select" id="owner_id" name="owner_id" required>
                    <option value="">Choose...</option>
                    <c:forEach var="user" items="${users}" varStatus="status">
                        <option value="${user.id}">${user.username}</option>
                    </c:forEach>
                </select>
                <div class="invalid-feedback">
                    Please select an owner.
                </div>
            </div>
        </div>
        <c:if test ="${pageContext.request.isUserInRole('WRITE_CARS')}">
        <button class="btn btn-primary btn-lg" type="submit">Save</button>
        </c:if>
    </form>
</t:pageTemplate>