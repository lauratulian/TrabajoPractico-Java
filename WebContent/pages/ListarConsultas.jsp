<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="entities.Consulta" %>
<%@ page import="java.util.LinkedList" %>
<%@ page import="java.net.URLEncoder" %>
<%@ page import="java.time.format.DateTimeFormatter" %>
<%@ page import="util.Html" %>
<%
    LinkedList<Consulta> consultas = (LinkedList<Consulta>) request.getAttribute("consultas");
    String filtro = (String) request.getAttribute("filtro");
    int pendientes = (Integer) request.getAttribute("pendientes");
    DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    String ctx = request.getContextPath();
%>
<jsp:include page="header.jsp"/>
<jsp:include page="menuAdmin.jsp"><jsp:param name="activo" value="consultas"/></jsp:include>

<div class="container my-4">
    <h3 class="mb-3">Consultas recibidas</h3>

    <jsp:include page="mensaje.jsp"/>

    <ul class="nav nav-pills mb-4">
        <li class="nav-item">
            <a class="nav-link <%= "pendientes".equals(filtro) ? "active" : "" %>" href="<%= ctx %>/consultas?filtro=pendientes">
                Pendientes <span class="badge bg-warning text-dark"><%= pendientes %></span>
            </a>
        </li>
        <li class="nav-item">
            <a class="nav-link <%= "respondidas".equals(filtro) ? "active" : "" %>" href="<%= ctx %>/consultas?filtro=respondidas">Respondidas</a>
        </li>
        <li class="nav-item">
            <a class="nav-link <%= "todas".equals(filtro) ? "active" : "" %>" href="<%= ctx %>/consultas?filtro=todas">Todas</a>
        </li>
    </ul>

    <% if (consultas.isEmpty()) { %>
        <div class="alert alert-light border">No hay consultas en esta lista.</div>
    <% } %>

    <% for (Consulta c : consultas) {
        String asunto = (c.getAsunto() == null || c.getAsunto().isEmpty()) ? "Tu consulta en Trama" : c.getAsunto();
        String mailto = "mailto:" + c.getMail() + "?subject=" + URLEncoder.encode("Re: " + asunto, "UTF-8").replace("+", "%20");
    %>
    <div class="card shadow-sm mb-3 <%= c.isRespondida() ? "border-success" : "" %>">
        <div class="card-header d-flex justify-content-between align-items-center flex-wrap gap-2">
            <div>
                <strong><%= Html.escapar(c.getNombre()) %></strong>
                <span class="text-muted">&lt;<%= Html.escapar(c.getMail()) %>&gt;</span>
                <span class="text-muted small ms-2"><%= c.getFecha() != null ? c.getFecha().format(formato) : "" %></span>
                <% if (c.isRespondida()) { %>
                    <span class="badge bg-success ms-2">Respondida</span>
                <% } else { %>
                    <span class="badge bg-warning text-dark ms-2">Pendiente</span>
                <% } %>
            </div>
            <div class="d-flex gap-2">
                <a href="<%= Html.escapar(mailto) %>" class="btn btn-outline-primary btn-sm">Responder por mail</a>
                <form action="<%= ctx %>/consultas" method="post" class="m-0">
                    <input type="hidden" name="id" value="<%= c.getId() %>">
                    <input type="hidden" name="filtro" value="<%= filtro %>">
                    <% if (c.isRespondida()) { %>
                        <input type="hidden" name="accion" value="Pendiente">
                        <button type="submit" class="btn btn-outline-secondary btn-sm">Volver a pendiente</button>
                    <% } else { %>
                        <input type="hidden" name="accion" value="Respondida">
                        <button type="submit" class="btn btn-success btn-sm">Marcar respondida</button>
                    <% } %>
                </form>
                <form action="<%= ctx %>/consultas" method="post" class="m-0"
                      onsubmit="return confirm('¿Eliminar la consulta?');">
                    <input type="hidden" name="accion" value="Eliminar">
                    <input type="hidden" name="id" value="<%= c.getId() %>">
                    <input type="hidden" name="filtro" value="<%= filtro %>">
                    <button type="submit" class="btn btn-outline-danger btn-sm">Eliminar</button>
                </form>
            </div>
        </div>
        <div class="card-body">
            <% if (c.getAsunto() != null && !c.getAsunto().isEmpty()) { %>
                <h6 class="card-title"><%= Html.escapar(c.getAsunto()) %></h6>
            <% } %>
            <p class="card-text mb-0" style="white-space: pre-wrap;"><%= Html.escapar(c.getMensaje()) %></p>
        </div>
    </div>
    <% } %>
</div>

<jsp:include page="finAdmin.jsp"/>
<jsp:include page="footer.jsp"/>