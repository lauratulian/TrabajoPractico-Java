<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<jsp:include page="header.jsp"/>

<div class="container my-5">

    <div class="row mb-5">
        <div class="col-md-6">
            <h1 class="fw-bold">Bienvenido a Trama</h1>
            <p class="text-muted">
                Descubrí nuestras últimas novedades y libros destacados.
            </p>
            <a href="<%= request.getContextPath() %>/controlador?menu=Catalogo" class="btn btn-info text-white">
                Ver catálogo completo
            </a>
        </div>
    </div>

    <h3 class="mb-4">Novedades</h3>

    <jsp:include page="tarjetasLibros.jsp"/>
</div>

<jsp:include page="footer.jsp"/>