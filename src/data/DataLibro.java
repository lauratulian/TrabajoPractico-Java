package data;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import entities.Autor;
import entities.Categoria;
import entities.Editorial;
import entities.FiltroLibros;
import entities.Libro;

public class DataLibro {
	
	/** Todos los libros, también los dados de baja (para el admin). */
	public LinkedList<Libro> getAll() {
		return listarCon("ORDER BY l.activo DESC, l.titulo");
	}

	public Libro getById(int idLibro) {
		Libro libro=null;
		PreparedStatement stmt=null;
		ResultSet rs=null;
		try {
			stmt=DbConnector.getInstancia().getConn().prepareStatement(
					"SELECT * FROM libro WHERE id_libro=?"
					);
			stmt.setInt(1, idLibro);
			rs=stmt.executeQuery();
			if(rs!=null && rs.next()) {
				libro=new Libro();
				libro.setId(rs.getInt("id_libro"));
				libro.setTitulo(rs.getString("titulo"));
				libro.setDescripcion(rs.getString("descripcion"));
				libro.setIsbn(rs.getString("isbn"));
				libro.setPeso(rs.getString("peso"));
				libro.setIdioma(rs.getString("idioma"));
				libro.setPrecio(rs.getDouble("precio"));
				libro.setFecha_publicacion(rs.getObject("fecha_publicacion", LocalDate.class));
				libro.setCantidad_paginas(rs.getInt("cantidad_paginas"));
				libro.setStock(rs.getInt("stock"));
				libro.setImagen(rs.getString("imagen"));
				libro.setActivo(rs.getBoolean("activo"));
				
			 
				Categoria categoriaToSearch = new Categoria();
				DataCategoria dataCategoria = new DataCategoria();
				categoriaToSearch.setId(rs.getInt("categoria"));
				libro.setCategoria(dataCategoria.getById(categoriaToSearch));
				
				Autor autorToSearch = new Autor();
				DataAutor dataAutor = new DataAutor();
				autorToSearch.setId(rs.getInt("autor"));
				libro.setAutor(dataAutor.getById(autorToSearch));
				
				
				Editorial editorialToSearch = new Editorial();
				DataEditorial dataEditorial = new DataEditorial();
				editorialToSearch.setId(rs.getInt("editorial"));
				libro.setEditorial(dataEditorial.getById(editorialToSearch));
				
			}
		} catch (SQLException e) {
			throw new DataAccessException("Error en DataLibro.getById", e);
		}finally {
			try {
				if(rs!=null) {rs.close();}
				if(stmt!=null) {stmt.close();}
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		
		return libro;
	}
	
	
	public Libro getByTitulo(String titulo) {
		Libro libro=null;
		PreparedStatement stmt=null;
		ResultSet rs=null;
		try {
			stmt=DbConnector.getInstancia().getConn().prepareStatement(
					"SELECT * FROM libro WHERE titulo=?"
					);
			stmt.setString(1, titulo);
			rs=stmt.executeQuery();
			if(rs!=null && rs.next()) {
				libro=new Libro();
				libro.setId(rs.getInt("id_libro"));
				libro.setTitulo(rs.getString("titulo"));
				libro.setDescripcion(rs.getString("descripcion"));
				libro.setIsbn(rs.getString("isbn"));
				libro.setPeso(rs.getString("peso"));
				libro.setIdioma(rs.getString("idioma"));
				libro.setPrecio(rs.getDouble("precio"));
				libro.setFecha_publicacion(rs.getObject("fecha_publicacion", LocalDate.class));
				libro.setCantidad_paginas(rs.getInt("cantidad_paginas"));
				libro.setStock(rs.getInt("stock"));
				libro.setImagen(rs.getString("imagen"));
				libro.setActivo(rs.getBoolean("activo"));
			 
				Categoria categoriaToSearch = new Categoria();
				DataCategoria dataCategoria = new DataCategoria();
				categoriaToSearch.setId(rs.getInt("categoria"));
				libro.setCategoria(dataCategoria.getById(categoriaToSearch));
				
				Autor autorToSearch = new Autor();
				DataAutor dataAutor = new DataAutor();
				autorToSearch.setId(rs.getInt("autor"));
				libro.setAutor(dataAutor.getById(autorToSearch));
				
				
				Editorial editorialToSearch = new Editorial();
				DataEditorial dataEditorial = new DataEditorial();
				editorialToSearch.setId(rs.getInt("editorial"));
				libro.setEditorial(dataEditorial.getById(editorialToSearch));
				
			}
		} catch (SQLException e) {
			throw new DataAccessException("Error en DataLibro.getByTitulo", e);
		}finally {
			try {
				if(rs!=null) {rs.close();}
				if(stmt!=null) {stmt.close();}
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		
		return libro;
	}
	
	public LinkedList<Libro> getByCategoria(Categoria categoria) {
		return listarCon("WHERE l.activo = TRUE AND l.categoria = ? ORDER BY l.titulo", categoria.getId());
	}

	public LinkedList<Libro> getByEditorial(Editorial editorial) {
		return listarCon("WHERE l.activo = TRUE AND l.editorial = ? ORDER BY l.titulo", editorial.getId());
	}

	public LinkedList<Libro> getByAutor(Autor autor) {
		return listarCon("WHERE l.activo = TRUE AND l.autor = ? ORDER BY l.titulo", autor.getId());
	}

	public LinkedList<Libro> buscar(FiltroLibros filtro) {
		StringBuilder sql = new StringBuilder("WHERE l.activo = TRUE");
		List<Object> parametros = new ArrayList<>();

		if (filtro.getTexto() != null) {
			sql.append(" AND (l.titulo LIKE ? OR a.descripcion LIKE ?)");
			String patron = "%" + filtro.getTexto() + "%";
			parametros.add(patron);
			parametros.add(patron);
		}
		if (filtro.getIdCategoria() > 0) {
			sql.append(" AND l.categoria = ?");
			parametros.add(filtro.getIdCategoria());
		}
		if (filtro.getIdAutor() > 0) {
			sql.append(" AND l.autor = ?");
			parametros.add(filtro.getIdAutor());
		}
		if (filtro.getIdEditorial() > 0) {
			sql.append(" AND l.editorial = ?");
			parametros.add(filtro.getIdEditorial());
		}
		if (filtro.isSoloConStock()) {
			sql.append(" AND l.stock > 0");
		}

		switch (filtro.getOrden()) {
			case FiltroLibros.ORDEN_TITULO:
				sql.append(" ORDER BY l.titulo");
				break;
			case FiltroLibros.ORDEN_PRECIO_MENOR:
				sql.append(" ORDER BY l.precio, l.titulo");
				break;
			case FiltroLibros.ORDEN_PRECIO_MAYOR:
				sql.append(" ORDER BY l.precio DESC, l.titulo");
				break;
			default:
				sql.append(" ORDER BY l.id_libro DESC");
		}

		return listarCon(sql.toString(), parametros.toArray());
	}

	public void actualizarImagen(int idLibro, String imagen) {
		PreparedStatement stmt = null;
		try {
			stmt = DbConnector.getInstancia().getConn().prepareStatement(
					"UPDATE libro SET imagen = ? WHERE id_libro = ?");
			stmt.setString(1, imagen);
			stmt.setInt(2, idLibro);
			stmt.executeUpdate();
		} catch (SQLException e) {
			throw new DataAccessException("Error en DataLibro.actualizarImagen", e);
		} finally {
			try {
				if (stmt != null) stmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}

	public LinkedList<Libro> getNovedades(int cantidad) {
		return listarCon("WHERE l.activo = TRUE ORDER BY l.id_libro DESC LIMIT ?", cantidad);
	}
	
	private LinkedList<Libro> listarCon(String filtro, Object... parametros) {
		PreparedStatement stmt = null;
		ResultSet rs = null;
		LinkedList<Libro> libros = new LinkedList<>();
		try {
			stmt = DbConnector.getInstancia().getConn().prepareStatement(
					"SELECT l.*, c.descripcion AS desc_categoria, a.descripcion AS desc_autor, e.descripcion AS desc_editorial "
					+ "FROM libro l "
					+ "INNER JOIN categoria c ON l.categoria = c.id_categoria "
					+ "INNER JOIN autor a ON l.autor = a.id_autor "
					+ "INNER JOIN editorial e ON l.editorial = e.id_editorial "
					+ filtro);
			for (int i = 0; i < parametros.length; i++) {
				stmt.setObject(i + 1, parametros[i]);
			}
			rs = stmt.executeQuery();
			while (rs.next()) {
				Libro libro = new Libro();
				libro.setId(rs.getInt("id_libro"));
				libro.setTitulo(rs.getString("titulo"));
				libro.setDescripcion(rs.getString("descripcion"));
				libro.setIsbn(rs.getString("isbn"));
				libro.setPeso(rs.getString("peso"));
				libro.setIdioma(rs.getString("idioma"));
				libro.setFecha_publicacion(rs.getObject("fecha_publicacion", LocalDate.class));
				libro.setCantidad_paginas(rs.getInt("cantidad_paginas"));
				libro.setStock(rs.getInt("stock"));
				libro.setPrecio(rs.getDouble("precio"));
				libro.setImagen(rs.getString("imagen"));
				libro.setActivo(rs.getBoolean("activo"));

				Categoria categoria = new Categoria();
				categoria.setId(rs.getInt("categoria"));
				categoria.setDescripcion(rs.getString("desc_categoria"));
				libro.setCategoria(categoria);

				Autor autor = new Autor();
				autor.setId(rs.getInt("autor"));
				autor.setDescripcion(rs.getString("desc_autor"));
				libro.setAutor(autor);

				Editorial editorial = new Editorial();
				editorial.setId(rs.getInt("editorial"));
				editorial.setDescripcion(rs.getString("desc_editorial"));
				libro.setEditorial(editorial);

				libros.add(libro);
			}
		} catch (SQLException e) {
			throw new DataAccessException("Error en DataLibro.listarCon", e);
		} finally {
			try {
				if (rs != null) rs.close();
				if (stmt != null) stmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		return libros;
	}
	
	public void add(Libro libro) {
		PreparedStatement stmt= null;
		ResultSet keyResultSet=null;
		try {
			stmt=DbConnector.getInstancia().getConn().
					prepareStatement(
							"INSERT into libro(titulo, descripcion, isbn, peso, idioma, fecha_publicacion, cantidad_paginas, stock, precio, categoria, autor, editorial, imagen) values(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
							PreparedStatement.RETURN_GENERATED_KEYS
							);
			stmt.setString(1, libro.getTitulo());
			stmt.setString(2, libro.getDescripcion());
			stmt.setString(3, libro.getIsbn());
			stmt.setString(4, libro.getPeso());
			stmt.setString(5, libro.getIdioma());
			stmt.setObject(6, libro.getFecha_publicacion());;
			stmt.setInt(7, libro.getCantidad_paginas());
			stmt.setInt(8, libro.getStock());
			stmt.setDouble(9, libro.getPrecio());
			stmt.setInt(10, libro.getCategoria().getId());
		    stmt.setInt(11, libro.getAutor().getId());
		    stmt.setInt(12, libro.getEditorial().getId());
		    stmt.setString(13, libro.getImagen());
		    
		    DataAutor dataAutor= new DataAutor();
			dataAutor.setAutorLibro(libro.getAutor(), libro);
			
			DataEditorial dataEditorial= new DataEditorial();
			dataEditorial.setEditorialLibro(libro.getEditorial(), libro);
			
			DataCategoria dataCategoria= new DataCategoria();
			dataCategoria.setCategoriaLibro(libro.getCategoria(), libro);
			stmt.executeUpdate();
			
			keyResultSet=stmt.getGeneratedKeys();
            if(keyResultSet!=null && keyResultSet.next()){
                libro.setId(keyResultSet.getInt(1));
            }
            
            

		} catch (SQLException e) {
            throw new DataAccessException("Error en DataLibro.add", e);
		} finally {
            try {
                if(keyResultSet!=null)keyResultSet.close();
                if(stmt!=null)stmt.close();
                DbConnector.getInstancia().releaseConn();
            } catch (SQLException e) {
            	e.printStackTrace();
            }
		}

	}
	
	public void update(Libro libro) {
		PreparedStatement stmt= null;
		try {
			stmt=DbConnector.getInstancia().getConn().
					prepareStatement(
							"UPDATE libro set titulo = ?, descripcion = ?, isbn = ?, peso = ?, idioma = ?, fecha_publicacion = ?, cantidad_paginas = ?, stock = ?, precio = ?, categoria = ?, autor = ?, editorial = ?, imagen = ? WHERE id_libro=?");
			stmt.setString(1, libro.getTitulo());
			stmt.setString(2, libro.getDescripcion());
			stmt.setString(3, libro.getIsbn());
			stmt.setString(4, libro.getPeso());
			stmt.setString(5, libro.getIdioma());
			stmt.setObject(6, libro.getFecha_publicacion());;
			stmt.setInt(7, libro.getCantidad_paginas());
			stmt.setInt(8, libro.getStock());
			stmt.setDouble(9, libro.getPrecio());
			stmt.setInt(10, libro.getCategoria().getId());
			stmt.setInt(11, libro.getAutor().getId());
			stmt.setInt(12, libro.getEditorial().getId());
			stmt.setString(13, libro.getImagen());
			stmt.setInt(14, libro.getId());
			
			stmt.executeUpdate();
		} catch (SQLException e) {
            throw new DataAccessException("Error en DataLibro.update", e);
		} finally {
            try {
                if(stmt!=null)stmt.close();
                DbConnector.getInstancia().releaseConn();
            } catch (SQLException e) {
            	e.printStackTrace();
            }
		}
	}

	/**
	 * Baja lógica: el libro deja de aparecer en el catálogo y no se puede comprar,
	 * pero sigue figurando en los pedidos viejos y se puede reactivar.
	 */
	public void cambiarActivo(int idLibro, boolean activo) {
		PreparedStatement stmt = null;
		try {
			stmt = DbConnector.getInstancia().getConn().prepareStatement(
					"UPDATE libro SET activo = ? WHERE id_libro = ?");
			stmt.setBoolean(1, activo);
			stmt.setInt(2, idLibro);
			stmt.executeUpdate();
		} catch (SQLException e) {
			throw new DataAccessException("Error en DataLibro.cambiarActivo", e);
		} finally {
			try {
				if (stmt != null) stmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}
}
