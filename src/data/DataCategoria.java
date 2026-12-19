package data;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedList;

import entities.Categoria;
import entities.Libro;

public class DataCategoria {
	
	public LinkedList<Categoria> getAll(){
		Statement stmt=null;
		ResultSet rs=null;
		LinkedList<Categoria> categorias= new LinkedList<>();
		
		try {
			stmt= DbConnector.getInstancia().getConn().createStatement();
			rs= stmt.executeQuery("SELECT x.*, COUNT(l.id_libro) AS cantidad FROM categoria x LEFT JOIN libro l ON l.categoria = x.id_categoria AND l.activo = TRUE GROUP BY x.id_categoria, x.descripcion, x.activo ORDER BY x.activo DESC, x.descripcion");
			if(rs!=null) {
				while(rs.next()) {
					Categoria categoria =new Categoria();
					categoria.setId(rs.getInt("id_categoria"));
					categoria.setDescripcion(rs.getString("descripcion"));
					categoria.setActivo(rs.getBoolean("activo"));
					categoria.setCantidadLibros(rs.getInt("cantidad"));
					categorias.add(categoria);
				}
			}
			
		} catch (SQLException e) {
			throw new DataAccessException("Error en DataCategoria.getAll", e);
		} finally {
			try {
				if(rs!=null) {rs.close();}
				if(stmt!=null) {stmt.close();}
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		
		
		return categorias;
	}
	
	public Categoria getById(Categoria cat) {
		Categoria categoria=null;
		PreparedStatement stmt=null;
		ResultSet rs=null;
		try {
			stmt=DbConnector.getInstancia().getConn().prepareStatement(
					"SELECT * FROM categoria WHERE id_categoria=?"
					);
			stmt.setInt(1, cat.getId());
			rs=stmt.executeQuery();
			if(rs!=null && rs.next()) {
				categoria=new Categoria();
				categoria.setId(rs.getInt("id_categoria"));
				categoria.setDescripcion(rs.getString("descripcion"));
				categoria.setActivo(rs.getBoolean("activo"));
			}
		} catch (SQLException e) {
			throw new DataAccessException("Error en DataCategoria.getById", e);
		}finally {
			try {
				if(rs!=null) {rs.close();}
				if(stmt!=null) {stmt.close();}
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		
		return categoria;
	}
	
	public Categoria getByDesc(String descripcion) {
		Categoria categoria=null;
		PreparedStatement stmt=null;
		ResultSet rs=null;
		try {
			stmt=DbConnector.getInstancia().getConn().prepareStatement(
					"SELECT * FROM categoria WHERE descripcion=?"
					);
			stmt.setString(1, descripcion);
			rs=stmt.executeQuery();
			if(rs!=null && rs.next()) {
				categoria=new Categoria();
				categoria.setId(rs.getInt("id_categoria"));
				categoria.setDescripcion(rs.getString("descripcion"));
				categoria.setActivo(rs.getBoolean("activo"));
			}
		} catch (SQLException e) {
			throw new DataAccessException("Error en DataCategoria.getByDesc", e);
		}finally {
			try {
				if(rs!=null) {rs.close();}
				if(stmt!=null) {stmt.close();}
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		
		return categoria;
	}
	public void setCategoriaLibro(Categoria cat, Libro lib) {
		PreparedStatement stmt=null;
		ResultSet rs=null;
		try {
			stmt=DbConnector.getInstancia().getConn().prepareStatement(
					"SELECT categoria.* FROM categoria INNER JOIN libro ON categoria.id_categoria = libro.categoria WHERE libro.id_libro= ?"
					);
			stmt.setInt(1, lib.getId());
			rs= stmt.executeQuery();
			if(rs!=null) {
				while(rs.next()) {
					cat.setId(rs.getInt("id_categoria"));
					cat.setDescripcion(rs.getString("descripcion"));
					cat.setActivo(rs.getBoolean("activo"));
					lib.setCategoria(cat);
				}
			}
		} catch (SQLException e) {
			throw new DataAccessException("Error en DataCategoria.setCategoriaLibro", e);
		}finally {
			try {
				if(rs!=null) {rs.close();}
				if(stmt!=null) {stmt.close();}
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}
	
	public void add(Categoria categoria) {
		PreparedStatement stmt= null;
		ResultSet keyResultSet=null;
		try {
			stmt=DbConnector.getInstancia().getConn().
					prepareStatement(
							"INSERT into categoria(descripcion) values(?)",
							PreparedStatement.RETURN_GENERATED_KEYS
							);
			stmt.setString(1, categoria.getDescripcion());
			stmt.executeUpdate();
			
			keyResultSet=stmt.getGeneratedKeys();
            if(keyResultSet!=null && keyResultSet.next()){
                categoria.setId(keyResultSet.getInt(1));
            }

			
		} catch (SQLException e) {
            throw new DataAccessException("Error en DataCategoria.add", e);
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
	
	public void update(Categoria categoria) {
		PreparedStatement stmt= null;
		try {
			stmt=DbConnector.getInstancia().getConn().
					prepareStatement(
							"UPDATE categoria set descripcion=? WHERE id_categoria=?");
			stmt.setString(1, categoria.getDescripcion());
			stmt.setInt(2, categoria.getId());
			stmt.executeUpdate();
		} catch (SQLException e) {
            throw new DataAccessException("Error en DataCategoria.update", e);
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
	 * Para los formularios y filtros del catálogo: solo categorias activas.
	 */
	public LinkedList<Categoria> getActivos() {
		PreparedStatement stmt = null;
		ResultSet rs = null;
		LinkedList<Categoria> lista = new LinkedList<>();
		try {
			stmt = DbConnector.getInstancia().getConn().prepareStatement(
					"SELECT * FROM categoria WHERE activo = TRUE ORDER BY descripcion");
			rs = stmt.executeQuery();
			while (rs.next()) {
				Categoria item = new Categoria();
				item.setId(rs.getInt("id_categoria"));
				item.setDescripcion(rs.getString("descripcion"));
				item.setActivo(true);
				lista.add(item);
			}
		} catch (SQLException e) {
			throw new DataAccessException("Error en DataCategoria.getActivos", e);
		} finally {
			try {
				if (rs != null) rs.close();
				if (stmt != null) stmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		return lista;
	}

	/** Cuántos libros activos usan esta categoria. */
	public int contarLibrosActivos(int id) {
		PreparedStatement stmt = null;
		ResultSet rs = null;
		try {
			stmt = DbConnector.getInstancia().getConn().prepareStatement(
					"SELECT COUNT(*) FROM libro WHERE categoria = ? AND activo = TRUE");
			stmt.setInt(1, id);
			rs = stmt.executeQuery();
			rs.next();
			return rs.getInt(1);
		} catch (SQLException e) {
			throw new DataAccessException("Error en DataCategoria.contarLibrosActivos", e);
		} finally {
			try {
				if (rs != null) rs.close();
				if (stmt != null) stmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}

	/** Baja lógica: no se borra, se marca como inactiva. */
	public void cambiarActivo(int id, boolean activo) {
		PreparedStatement stmt = null;
		try {
			stmt = DbConnector.getInstancia().getConn().prepareStatement(
					"UPDATE categoria SET activo = ? WHERE id_categoria = ?");
			stmt.setBoolean(1, activo);
			stmt.setInt(2, id);
			stmt.executeUpdate();
		} catch (SQLException e) {
			throw new DataAccessException("Error en DataCategoria.cambiarActivo", e);
		} finally {
			try {
				if (stmt != null) stmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}
	
	public LinkedList<Categoria> getConLibros() {
		PreparedStatement stmt = null;
		ResultSet rs = null;
		LinkedList<Categoria> categorias = new LinkedList<>();
		try {
			stmt = DbConnector.getInstancia().getConn().prepareStatement(
					"SELECT c.id_categoria, c.descripcion, COUNT(l.id_libro) AS cantidad "
					+ "FROM categoria c INNER JOIN libro l ON l.categoria = c.id_categoria AND l.activo = TRUE "
					+ "WHERE c.activo = TRUE "
					+ "GROUP BY c.id_categoria, c.descripcion ORDER BY c.descripcion");
			rs = stmt.executeQuery();
			while (rs.next()) {
				Categoria c = new Categoria();
				c.setId(rs.getInt("id_categoria"));
				c.setDescripcion(rs.getString("descripcion"));
				c.setCantidadLibros(rs.getInt("cantidad"));
				categorias.add(c);
			}
		} catch (SQLException e) {
			throw new DataAccessException("Error en DataCategoria.getConLibros", e);
		} finally {
			try {
				if (rs != null) rs.close();
				if (stmt != null) stmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		return categorias;
	}
}