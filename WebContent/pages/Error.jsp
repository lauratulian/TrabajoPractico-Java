<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%
    Integer codigo = (Integer) request.getAttribute("javax.servlet.error.status_code");
    if (codigo == null) { codigo = 500; }
    boolean noEncontrada = codigo == 404;

    Throwable causa = (Throwable) request.getAttribute("javax.servlet.error.exception");
    if (causa != null) {
        application.log("Error no controlado en " + request.getAttribute("javax.servlet.error.request_uri"), causa);
    }
    boolean errorDeBase = false;
    for (Throwable t = causa; t != null; t = t.getCause()) {
        if (t instanceof data.DataAccessException) {
            errorDeBase = true;
        }
    }
    response.setStatus(codigo);
%>
<jsp:include page="header.jsp"/>

<div class="container my-5">
    <div class="row justify-content-center">
        <div class="col-md-7 text-center">
            <h1 class="display-4 text-muted"><%= codigo %></h1>
            <% if (noEncontrada) { %>
                <h3 class="mb-3">No encontramos esa página</h3>
                <p class="text-muted">Puede que el link esté mal escrito o que la página ya no exista.</p>
            <% } else if (errorDeBase) { %>
                <h3 class="mb-3">La operación no pudo completarse</h3>
                <p class="text-muted">
                    No pudimos comunicarnos con la base de datos. No se guardó ningún cambio.
                    Probá de nuevo en unos minutos.
                </p>
            <% } else { %>
                <h3 class="mb-3">Algo salió mal</h3>
                <p class="text-muted">
                    Tuvimos un problema al procesar tu pedido. Ya quedó registrado para revisarlo.
                    Probá de nuevo en unos minutos.
                </p>
            <% } %>
            <a href="<%= request.getContextPath() %>/controlador?menu=Principal" class="btn btn-info text-white">
                Volver al inicio
            </a>
        </div>
    </div>
</div>

<jsp:include page="footer.jsp"/>