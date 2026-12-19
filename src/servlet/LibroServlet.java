package servlet;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;

import entities.Autor;
import entities.Categoria;
import entities.Editorial;
import entities.Libro;
import logic.AutorLogic;
import logic.CategoriaLogic;
import logic.EditorialLogic;
import logic.LibroLogic;
import logic.BuscadorTapas;

@WebServlet("/libros")
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024,
    maxFileSize = 1024 * 1024 * 5,
    maxRequestSize = 1024 * 1024 * 10
)
public class LibroServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final LibroLogic libroLogic = new LibroLogic();
    private final CategoriaLogic categoriaLogic = new CategoriaLogic();
    private final AutorLogic autorLogic = new AutorLogic();
    private final EditorialLogic editorialLogic = new EditorialLogic();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String accion = request.getParameter("accion");

        if ("Nuevo".equals(accion)) {
            request.setAttribute("categorias", categoriaLogic.getActivos());
            request.getRequestDispatcher("pages/FormLibro.jsp").forward(request, response);
            return;
        }

        if ("Editar".equals(accion)) {
            Libro libro = libroLogic.getById(leerEntero(request.getParameter("id")));
            if (libro == null) {
                redirigirConMensaje(request, response, "El libro no existe.", "danger");
                return;
            }
            request.setAttribute("libro", libro);
            request.setAttribute("categorias", categoriaLogic.getActivos());
            request.getRequestDispatcher("pages/FormLibro.jsp").forward(request, response);
            return;
        }

        request.setAttribute("libros", libroLogic.getAll());
        request.getRequestDispatcher("pages/ListarLibro.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String accion = request.getParameter("accion");

        if ("Agregar".equals(accion)) {
            guardar(request, response, true);
        } else if ("Actualizar".equals(accion)) {
            guardar(request, response, false);
        } else if ("Baja".equals(accion)) {
            libroLogic.darDeBaja(leerEntero(request.getParameter("id")));
            redirigirConMensaje(request, response,
                    "Libro dado de baja. Ya no aparece en el catálogo, pero sigue en los pedidos.", "success");
        } else if ("Reactivar".equals(accion)) {
            String error = libroLogic.reactivar(leerEntero(request.getParameter("id")));
            if (error == null) {
                redirigirConMensaje(request, response, "Libro reactivado. Ya aparece de nuevo en el catálogo.", "success");
            } else {
                redirigirConMensaje(request, response, error, "warning");
            }
        } else if ("BuscarTapas".equals(accion)) {
            buscarTapas(request, response);
        } else {
            response.sendRedirect(request.getContextPath() + "/libros");
        }
    }

    private void guardar(HttpServletRequest request, HttpServletResponse response, boolean esAlta)
            throws ServletException, IOException {

        Libro libro = new Libro();
        String error = leerFormulario(request, libro);

        if (!esAlta) {
            libro.setId(leerEntero(request.getParameter("id")));
            Libro original = libroLogic.getById(libro.getId());
            if (original == null) {
                redirigirConMensaje(request, response, "El libro no existe.", "danger");
                return;
            }
            libro.setImagen(original.getImagen());
        }

        if (error != null) {
            volverAlFormulario(request, response, libro, error);
            return;
        }

        String imagen = guardarImagen(request.getPart("imagen"));
        String link = request.getParameter("txtImagenUrl");
        link = (link == null) ? "" : link.trim();

        if (imagen != null) {
            libro.setImagen(imagen);
        } else if (!link.isEmpty()) {
            if (!libroLogic.esLinkDeImagenValido(link)) {
                volverAlFormulario(request, response, libro,
                        "El link de la tapa tiene que empezar con http:// o https:// y tener hasta 255 caracteres.");
                return;
            }
            libro.setImagen(link);
        }
        libro.setAutor(buscarOCrearAutor(libro.getAutor().getDescripcion()));
        libro.setEditorial(buscarOCrearEditorial(libro.getEditorial().getDescripcion()));

        if (esAlta) {
            libroLogic.add(libro);
            redirigirConMensaje(request, response, "Libro agregado correctamente.", "success");
        } else {
            libroLogic.update(libro);
            redirigirConMensaje(request, response, "Libro actualizado correctamente.", "success");
        }
    }
    
    private void buscarTapas(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        int[] resultado = libroLogic.completarTapas(new BuscadorTapas());
        int encontradas = resultado[0];
        int sinImagen = resultado[1];

        if (sinImagen == 0) {
            redirigirConMensaje(request, response, "Todos los libros ya tienen tapa.", "success");
        } else if (encontradas == 0) {
            redirigirConMensaje(request, response,
                    "No encontramos tapas para los " + sinImagen + " libros sin imagen. "
                    + "Revisá la conexión a internet o cargalas a mano con Editar.", "warning");
        } else {
            redirigirConMensaje(request, response,
                    "Encontramos " + encontradas + " tapas de " + sinImagen + " libros sin imagen."
                    + (encontradas < sinImagen ? " Los que faltan los podés cargar a mano con Editar." : ""),
                    "success");
        }
    }

    private String leerFormulario(HttpServletRequest request, Libro libro) {
        libro.setTitulo(limpiar(request.getParameter("txtTitulo")));
        libro.setDescripcion(limpiar(request.getParameter("txtDescripcion")));
        libro.setIsbn(limpiar(request.getParameter("txtIsbn")));
        libro.setPeso(limpiar(request.getParameter("txtPeso")));
        libro.setIdioma(limpiar(request.getParameter("txtIdioma")));

        Categoria categoria = new Categoria();
        categoria.setId(leerEntero(request.getParameter("txtCategoria")));
        libro.setCategoria(categoria);

        Autor autor = new Autor();
        autor.setDescripcion(limpiar(request.getParameter("txtAutor")));
        libro.setAutor(autor);

        Editorial editorial = new Editorial();
        editorial.setDescripcion(limpiar(request.getParameter("txtEditorial")));
        libro.setEditorial(editorial);

        if (vacio(libro.getTitulo())) {
            return "El título es obligatorio.";
        }
        if (categoria.getId() <= 0) {
            return "Elegí una categoría.";
        }
        if (vacio(autor.getDescripcion()) || vacio(editorial.getDescripcion())) {
            return "El autor y la editorial son obligatorios.";
        }

        try {
            libro.setPrecio(Double.parseDouble(request.getParameter("txtPrecio")));
            libro.setStock(Integer.parseInt(request.getParameter("txtStock")));
        } catch (NumberFormatException | NullPointerException e) {
            return "El precio y el stock son obligatorios y deben ser números.";
        }
        if (libro.getPrecio() < 0 || libro.getStock() < 0) {
            return "El precio y el stock no pueden ser negativos.";
        }

        String paginas = request.getParameter("txtCantidadPaginas");
        if (!vacio(paginas)) {
            int cantidad = leerEntero(paginas);
            if (cantidad <= 0) {
                return "La cantidad de páginas debe ser un número mayor a 0.";
            }
            libro.setCantidad_paginas(cantidad);
        }

        String fecha = request.getParameter("txtFechaPublicacion");
        if (!vacio(fecha)) {
            try {
                libro.setFecha_publicacion(LocalDate.parse(fecha));
            } catch (DateTimeParseException e) {
                return "La fecha de publicación no es válida.";
            }
        }

        return null;
    }

    private void volverAlFormulario(HttpServletRequest request, HttpServletResponse response,
                                    Libro libro, String error)
            throws ServletException, IOException {
        request.setAttribute("error", error);
        request.setAttribute("libro", libro);
        request.setAttribute("categorias", categoriaLogic.getActivos());
        request.getRequestDispatcher("pages/FormLibro.jsp").forward(request, response);
    }

    private String guardarImagen(Part filePart) throws IOException {
        if (filePart == null || filePart.getSize() == 0) {
            return null;
        }

        String nombreOriginal = Paths.get(filePart.getSubmittedFileName()).getFileName().toString();
        String fileName = System.currentTimeMillis() + "_" + nombreOriginal.replaceAll("[^a-zA-Z0-9._-]", "_");

        String uploadPath = getServletContext().getRealPath("/uploads/libros");
        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        filePart.write(uploadPath + File.separator + fileName);
        return "uploads/libros/" + fileName;
    }

    private Autor buscarOCrearAutor(String descripcion) {
        Autor autor = autorLogic.getByDesc(descripcion);
        if (autor == null) {
            autor = new Autor();
            autor.setDescripcion(descripcion);
            autorLogic.add(autor);
        } else if (!autor.isActivo()) {
            // Si cargan un libro con un autor dado de baja, vuelve a estar activo
            autorLogic.reactivar(autor.getId());
            autor.setActivo(true);
        }
        return autor;
    }

    private Editorial buscarOCrearEditorial(String descripcion) {
        Editorial editorial = editorialLogic.getByDesc(descripcion);
        if (editorial == null) {
            editorial = new Editorial();
            editorial.setDescripcion(descripcion);
            editorialLogic.add(editorial);
        } else if (!editorial.isActivo()) {
            // Si cargan un libro con una editorial dada de baja, vuelve a estar activa
            editorialLogic.reactivar(editorial.getId());
            editorial.setActivo(true);
        }
        return editorial;
    }

    private void redirigirConMensaje(HttpServletRequest request, HttpServletResponse response,
                                     String mensaje, String tipo) throws IOException {
        request.getSession().setAttribute("mensaje", mensaje);
        request.getSession().setAttribute("tipoMensaje", tipo);
        response.sendRedirect(request.getContextPath() + "/libros");
    }

    private int leerEntero(String valor) {
        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String limpiar(String valor) {
        return (valor == null) ? null : valor.trim();
    }

    private boolean vacio(String valor) {
        return valor == null || valor.trim().isEmpty();
    }
}