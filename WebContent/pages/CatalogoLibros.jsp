<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%
    String titulo = (String) request.getAttribute("titulo");
    String ctx = request.getContextPath();
%>
<jsp:include page="header.jsp"/>

<div class="container my-4">
    <nav class="mb-2">
        <a href="<%= ctx %>/controlador?menu=Catalogo" class="text-decoration-none">&larr; Volver al catálogo</a>
    </nav>
    <h3 class="mb-4"><%= titulo %></h3>

    <jsp:include page="tarjetasLibros.jsp"/>
</div>

<jsp:include page="footer.jsp"/>