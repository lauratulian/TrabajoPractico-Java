<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="entities.Libreria" %>
<%@ page import="java.util.LinkedList" %>
<%@ page import="java.net.URLEncoder" %>
<%@ page import="java.nio.charset.StandardCharsets" %>
<%@ page import="util.Html" %>
<%
    LinkedList<Libreria> librerias = (LinkedList<Libreria>) request.getAttribute("librerias");
%>
<jsp:include page="header.jsp"/>

<div class="container my-4">
    <h3 class="mb-4">Nuestros locales</h3>

    <% if (librerias == null || librerias.isEmpty()) { %>
        <div class="alert alert-light border">Todavía no hay locales cargados.</div>
    <% } %>

    <% for (Libreria l : librerias) {
           String mapa = "https://maps.google.com/maps?q="
                   + URLEncoder.encode(l.getDireccion(), StandardCharsets.UTF_8)
                   + "&z=16&output=embed";
    %>
    <div class="card shadow-sm mb-4">
        <div class="row g-0">
            <div class="col-md-5">
                <div class="card-body p-4">
                    <h4 class="card-title"><%= Html.escapar(l.getNombre()) %></h4>
                    <p class="mb-2"><strong>Dirección:</strong><br><%= Html.escapar(l.getDireccion()) %></p>
                    <% if (l.getContacto() != null && !l.getContacto().isEmpty()) { %>
                        <p class="mb-2"><strong>Teléfono:</strong><br><%= Html.escapar(l.getContacto()) %></p>
                    <% } %>
                    <% if (l.getMail() != null && !l.getMail().isEmpty()) { %>
                        <p class="mb-2"><strong>Mail:</strong><br>
                            <a href="mailto:<%= Html.escapar(l.getMail()) %>"><%= Html.escapar(l.getMail()) %></a></p>
                    <% } %>
                    <p class="mb-0 text-muted small">Lunes a viernes de 9 a 20 h · Sábados de 9 a 13 h</p>
                </div>
            </div>
            <div class="col-md-7">
                <iframe src="<%= mapa %>" class="w-100 h-100" style="min-height: 320px; border: 0;"
                        loading="lazy" title="Mapa de <%= Html.escapar(l.getNombre()) %>"></iframe>
            </div>
        </div>
    </div>
    <% } %>
</div>

<jsp:include page="footer.jsp"/>