<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<jsp:include page="header.jsp"/>

<div class="container my-5">
    <div class="row justify-content-center">
        <div class="col-md-6 text-center">
            <h1 class="display-4 text-danger">403</h1>
            <h3 class="mb-3">Acceso denegado</h3>
            <p class="text-muted">
                No tenés permisos para ver esta página.
                Si creés que es un error, ingresá con un usuario que tenga acceso.
            </p>
            <a href="<%= request.getContextPath() %>/controlador?menu=Principal" class="btn btn-info text-white">
                Volver al inicio
            </a>
            <% if (request.getSession(false) == null || request.getSession(false).getAttribute("usuario") == null) { %>
                <a href="<%= request.getContextPath() %>/pages/Login.jsp" class="btn btn-outline-secondary ms-2">Ingresar</a>
            <% } %>
        </div>
    </div>
</div>

<jsp:include page="footer.jsp"/>