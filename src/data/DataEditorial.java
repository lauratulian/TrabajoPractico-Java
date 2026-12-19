package data;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedList;

import entities.Editorial;
import entities.Libro;

public class DataEditorial {
	
	public LinkedList<Editorial> getAll(){
		Statement stmt=null;
		ResultSet rs=null;
		LinkedList<Editorial> editoriales= new LinkedList<>();
		
		try {
			stmt= DbConnector.getInstancia().getConn().createStatement();
			rs= stmt.executeQuery("SELECT x.*, COUNT(l.id_libro) AS cantidad FROM editorial x LEFT JOIN libro l ON l.editorial = x.id_editorial AND l.activo = TRUE GROUP BY x.id_editorial, x.descripcion, x.activo ORDER BY x.activo DESC, x.descripcion");
			if(rs!=null) {
				while(rs.next()) {
					Editorial editorial =new Editorial();
					editorial.setId(rs.getInt("id_editorial"));
					editorial.setDescripcion(rs.getString("descripcion"));
					editorial.setActivo(rs.getBoolean("activo"));
					editorial.setCantidadLibros(rs.getInt("cantidad"));
					editoriales.add(editorial);
				}
			}
			
		} catch (SQLException e) {
			throw new DataAccessException("Error en DataEditorial.getAll", e);
		} finally {
			try {
				if(rs!=null) {rs.close();}
				if(stmt!=null) {stmt.close();}
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		
		
		return editoriales;
	}
	
	public Editorial getById(Editorial editorialToSearch) {
		Editorial editorial=null;
		PreparedStatement stmt=null;
		ResultSet rs=null;
		try {
			stmt=DbConnector.getInstancia().getConn().prepareStatement(
					"SELECT * FROM editorial WHERE id_editorial=?"
					);
			stmt.setInt(1, editorialToSearch.getId());
			rs=stmt.executeQuery();
			if(rs!=null && rs.next()) {
				editorial=new Editorial();
				editorial.setId(rs.getInt("id_editorial"));
				editorial.setDescripcion(rs.getString("descripcion"));
				editorial.setActivo(rs.getBoolean("activo"));
			}
		} catch (SQLException e) {
			throw new DataAccessException("Error en DataEditorial.getById", e);
		}finally {
			try {
				if(rs!=null) {rs.close();}
				if(stmt!=null) {stmt.close();}
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		
		return editorial;
	}
	
	public Editorial getByDesc(String descripcion) {
		Editorial editorial=null;
		PreparedStatement stmt=null;
		ResultSet rs=null;
		try {
			stmt=DbConnector.getInstancia().getConn().prepareStatement(
					"SELECT * FROM editorial WHERE descripcion=?"
					);
			stmt.setString(1, descripcion);
			rs=stmt.executeQuery();
			if(rs!=null && rs.next()) {
				editorial=new Editorial();
				editorial.setId(rs.getInt("id_editorial"));
				editorial.setDescripcion(rs.getString("descripcion"));
				editorial.setActivo(rs.getBoolean("activo"));
			}
		} catch (SQLException e) {
			throw new DataAccessException("Error en DataEditorial.getByDesc", e);
		}finally {
			try {
				if(rs!=null) {rs.close();}
				if(stmt!=null) {stmt.close();}
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		
		return editorial;
	}
	
	public void setEditorialLibro(Editorial editorial, Libro lib) {
		PreparedStatement stmt=null;
		ResultSet rs=null;
		try {
			stmt=DbConnector.getInstancia().getConn().prepareStatement(
					  "SELECT editorial.* FROM editorial INNER JOIN libro ON editorial.id_editorial = libro.editorial WHERE libro.id_libro = ?"
					);
			stmt.setInt(1, lib.getId());
			rs= stmt.executeQuery();
			if(rs!=null) {
				while(rs.next()) {
					editorial.setId(rs.getInt("id_editorial"));
					editorial.setDescripcion(rs.getString("descripcion"));
					editorial.setActivo(rs.getBoolean("activo"));
					lib.setEditorial(editorial);
				}
			}
			
		} catch (SQLException e) {
			throw new DataAccessException("Error en DataEditorial.setEditorialLibro", e);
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
	
	public void add(Editorial editorial) {
		PreparedStatement stmt= null;
		ResultSet keyResultSet=null;
		try {
			stmt=DbConnector.getInstancia().getConn().
					prepareStatement(
							"INSERT into editorial(descripcion) values(?)",
							PreparedStatement.RETURN_GENERATED_KEYS
							);
			stmt.setString(1, editorial.getDescripcion());
			stmt.executeUpdate();
			
			keyResultSet=stmt.getGeneratedKeys();
            if(keyResultSet!=null && keyResultSet.next()){
                editorial.setId(keyResultSet.getInt(1));
            }

			
		} catch (SQLException e) {
            throw new DataAccessException("Error en DataEditorial.add", e);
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
	
	public void update(Editorial editorial) {
		PreparedStatement stmt= null;
		try {
			stmt=DbConnector.getInstancia().getConn().
					prepareStatement(
							"UPDATE editorial set descripcion=? WHERE id_editorial=?");
			stmt.setString(1, editorial.getDescripcion());
			stmt.setInt(2, editorial.getId());
			stmt.executeUpdate();
		} catch (SQLException e) {
            throw new DataAccessException("Error en DataEditorial.update", e);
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
	 * Para los formularios y filtros del catálogo: solo editoriales activas.
	 */
	public LinkedList<Editorial> getActivos() {
		PreparedStatement stmt = null;
		ResultSet rs = null;
		LinkedList<Editorial> lista = new LinkedList<>();
		try {
			stmt = DbConnector.getInstancia().getConn().prepareStatement(
					"SELECT * FROM editorial WHERE activo = TRUE ORDER BY descripcion");
			rs = stmt.executeQuery();
			while (rs.next()) {
				Editorial item = new Editorial();
				item.setId(rs.getInt("id_editorial"));
				item.setDescripcion(rs.getString("descripcion"));
				item.setActivo(true);
				lista.add(item);
			}
		} catch (SQLException e) {
			throw new DataAccessException("Error en DataEditorial.getActivos", e);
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

	/** Cuántos libros activos usan esta editorial. */
	public int contarLibrosActivos(int id) {
		PreparedStatement stmt = null;
		ResultSet rs = null;
		try {
			stmt = DbConnector.getInstancia().getConn().prepareStatement(
					"SELECT COUNT(*) FROM libro WHERE editorial = ? AND activo = TRUE");
			stmt.setInt(1, id);
			rs = stmt.executeQuery();
			rs.next();
			return rs.getInt(1);
		} catch (SQLException e) {
			throw new DataAccessException("Error en DataEditorial.contarLibrosActivos", e);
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
					"UPDATE editorial SET activo = ? WHERE id_editorial = ?");
			stmt.setBoolean(1, activo);
			stmt.setInt(2, id);
			stmt.executeUpdate();
		} catch (SQLException e) {
			throw new DataAccessException("Error en DataEditorial.cambiarActivo", e);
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