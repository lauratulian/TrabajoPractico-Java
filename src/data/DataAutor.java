package data;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedList;

import entities.Autor;
import entities.Libro;

public class DataAutor {
	
	public LinkedList<Autor> getAll(){
		Statement stmt=null;
		ResultSet rs=null;
		LinkedList<Autor> autores= new LinkedList<>();
		
		try {
			stmt= DbConnector.getInstancia().getConn().createStatement();
			rs= stmt.executeQuery("SELECT x.*, COUNT(l.id_libro) AS cantidad FROM autor x LEFT JOIN libro l ON l.autor = x.id_autor AND l.activo = TRUE GROUP BY x.id_autor, x.descripcion, x.activo ORDER BY x.activo DESC, x.descripcion");
			if(rs!=null) {
				while(rs.next()) {
					Autor autor =new Autor();
					autor.setId(rs.getInt("id_autor"));
					autor.setDescripcion(rs.getString("descripcion"));
					autor.setActivo(rs.getBoolean("activo"));
					autor.setCantidadLibros(rs.getInt("cantidad"));
					autores.add(autor);
				}
			}
			
		} catch (SQLException e) {
			throw new DataAccessException("Error en DataAutor.getAll", e);
		} finally {
			try {
				if(rs!=null) {rs.close();}
				if(stmt!=null) {stmt.close();}
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		
		
		return autores;
	}
	
	public Autor getById(Autor autorToSearcg) {
		Autor autor=null;
		PreparedStatement stmt=null;
		ResultSet rs=null;
		try {
			stmt=DbConnector.getInstancia().getConn().prepareStatement(
					"SELECT * FROM autor WHERE id_autor=?"
					);
			stmt.setInt(1, autorToSearcg.getId());
			rs=stmt.executeQuery();
			if(rs!=null && rs.next()) {
				autor=new Autor();
				autor.setId(rs.getInt("id_autor"));
				autor.setDescripcion(rs.getString("descripcion"));
				autor.setActivo(rs.getBoolean("activo"));
			}
		} catch (SQLException e) {
			throw new DataAccessException("Error en DataAutor.getById", e);
		}finally {
			try {
				if(rs!=null) {rs.close();}
				if(stmt!=null) {stmt.close();}
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		
		return autor;
	}
	
	public Autor getByDesc(String descripcion) {
		Autor autor=null;
		PreparedStatement stmt=null;
		ResultSet rs=null;
		try {
			stmt=DbConnector.getInstancia().getConn().prepareStatement(
					"SELECT * FROM autor WHERE descripcion=?"
					);
			stmt.setString(1, descripcion);
			rs=stmt.executeQuery();
			if(rs!=null && rs.next()) {
				autor=new Autor();
				autor.setId(rs.getInt("id_autor"));
				autor.setDescripcion(rs.getString("descripcion"));
				autor.setActivo(rs.getBoolean("activo"));
			}
		} catch (SQLException e) {
			throw new DataAccessException("Error en DataAutor.getByDesc", e);
		}finally {
			try {
				if(rs!=null) {rs.close();}
				if(stmt!=null) {stmt.close();}
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		
		return autor;
	}
	
	public void setAutorLibro(Autor autor, Libro lib) {
		PreparedStatement stmt=null;
		ResultSet rs=null;
		try {
			stmt=DbConnector.getInstancia().getConn().prepareStatement(
					"SELECT autor.* FROM autor INNER JOIN libro ON autor.id_autor = libro.autor WHERE libro.id_libro = ?"
					);
			stmt.setInt(1, lib.getId());
			rs= stmt.executeQuery();
			if(rs!=null) {
				while(rs.next()) {
					autor.setId(rs.getInt("id_autor"));
					autor.setDescripcion(rs.getString("descripcion"));
					autor.setActivo(rs.getBoolean("activo"));
					lib.setAutor(autor);
				}
			}
		} catch (SQLException e) {
			throw new DataAccessException("Error en DataAutor.setAutorLibro", e);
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
	
	public void add(Autor autor) {
		PreparedStatement stmt= null;
		ResultSet keyResultSet=null;
		try {
			stmt=DbConnector.getInstancia().getConn().
					prepareStatement(
							"INSERT into autor(descripcion) values(?)",
							PreparedStatement.RETURN_GENERATED_KEYS
							);
			stmt.setString(1, autor.getDescripcion());
			stmt.executeUpdate();
			
			keyResultSet=stmt.getGeneratedKeys();
            if(keyResultSet!=null && keyResultSet.next()){
                autor.setId(keyResultSet.getInt(1));
            }

			
		} catch (SQLException e) {
            throw new DataAccessException("Error en DataAutor.add", e);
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
	
	public void update(Autor autor) {
		PreparedStatement stmt= null;
		try {
			stmt=DbConnector.getInstancia().getConn().
					prepareStatement(
							"UPDATE autor set descripcion=? WHERE id_autor=?");
			stmt.setString(1, autor.getDescripcion());
			stmt.setInt(2, autor.getId());
			stmt.executeUpdate();
		} catch (SQLException e) {
            throw new DataAccessException("Error en DataAutor.update", e);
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
	 * Para los formularios y filtros del catálogo: solo autores activos.
	 */
	public LinkedList<Autor> getActivos() {
		PreparedStatement stmt = null;
		ResultSet rs = null;
		LinkedList<Autor> lista = new LinkedList<>();
		try {
			stmt = DbConnector.getInstancia().getConn().prepareStatement(
					"SELECT * FROM autor WHERE activo = TRUE ORDER BY descripcion");
			rs = stmt.executeQuery();
			while (rs.next()) {
				Autor item = new Autor();
				item.setId(rs.getInt("id_autor"));
				item.setDescripcion(rs.getString("descripcion"));
				item.setActivo(true);
				lista.add(item);
			}
		} catch (SQLException e) {
			throw new DataAccessException("Error en DataAutor.getActivos", e);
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

	/** Cuántos libros activos usan este autor. */
	public int contarLibrosActivos(int id) {
		PreparedStatement stmt = null;
		ResultSet rs = null;
		try {
			stmt = DbConnector.getInstancia().getConn().prepareStatement(
					"SELECT COUNT(*) FROM libro WHERE autor = ? AND activo = TRUE");
			stmt.setInt(1, id);
			rs = stmt.executeQuery();
			rs.next();
			return rs.getInt(1);
		} catch (SQLException e) {
			throw new DataAccessException("Error en DataAutor.contarLibrosActivos", e);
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

	/** Baja lógica: no se borra, se marca como inactivo. */
	public void cambiarActivo(int id, boolean activo) {
		PreparedStatement stmt = null;
		try {
			stmt = DbConnector.getInstancia().getConn().prepareStatement(
					"UPDATE autor SET activo = ? WHERE id_autor = ?");
			stmt.setBoolean(1, activo);
			stmt.setInt(2, id);
			stmt.executeUpdate();
		} catch (SQLException e) {
			throw new DataAccessException("Error en DataAutor.cambiarActivo", e);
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