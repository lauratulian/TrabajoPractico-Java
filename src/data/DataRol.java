package data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.LinkedList;

import entities.Persona;
import entities.Rol;

public class DataRol {
	
	public LinkedList<Rol> getAll(){
		Statement stmt=null;
		ResultSet rs=null;
		LinkedList<Rol> roles= new LinkedList<>();
		
		try {
			stmt= DbConnector.getInstancia().getConn().createStatement();
			rs= stmt.executeQuery("SELECT * FROM rol");
			if(rs!=null) {
				while(rs.next()) {
					Rol r=new Rol();
					r.setId(rs.getInt("id"));
					r.setDescripcion(rs.getString("descripcion"));
					roles.add(r);
				}
			}
			
		} catch (SQLException e) {
			throw new DataAccessException("Error en DataRol.getAll", e);
		} finally {
			try {
				if(rs!=null) {rs.close();}
				if(stmt!=null) {stmt.close();}
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		
		
		return roles;
	}
	
	public Rol getById(Rol rolToSearch) {
		Rol r=null;
		PreparedStatement stmt=null;
		ResultSet rs=null;
		try {
			stmt=DbConnector.getInstancia().getConn().prepareStatement(
					"SELECT * FROM rol WHERE id=?"
					);
			stmt.setInt(1, rolToSearch.getId());
			rs=stmt.executeQuery();
			if(rs!=null && rs.next()) {
				r=new Rol();
				r.setId(rs.getInt("id"));
				r.setDescripcion(rs.getString("descripcion"));
			}
		} catch (SQLException e) {
			throw new DataAccessException("Error en DataRol.getById", e);
		}finally {
			try {
				if(rs!=null) {rs.close();}
				if(stmt!=null) {stmt.close();}
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		
		return r;
	}
	
	public Rol getByDesc(Rol rolToSearch) {
		Rol r=null;
		PreparedStatement stmt=null;
		ResultSet rs=null;
		try {
			stmt=DbConnector.getInstancia().getConn().prepareStatement(
					"SELECT * FROM rol WHERE descripcion=?"
					);
			stmt.setString(1, rolToSearch.getDescripcion());
			rs=stmt.executeQuery();
			if(rs!=null && rs.next()) {
				r=new Rol();
				r.setId(rs.getInt("id"));
				r.setDescripcion(rs.getString("descripcion"));
			}
		} catch (SQLException e) {
			throw new DataAccessException("Error en DataRol.getByDesc", e);
		}finally {
			try {
				if(rs!=null) {rs.close();}
				if(stmt!=null) {stmt.close();}
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		
		return r;
	}
	
	public void setRoles(Persona per) {
		PreparedStatement stmt=null;
		ResultSet rs=null;
		try {
			stmt=DbConnector.getInstancia().getConn().prepareStatement(
					  "SELECT rol.* FROM rol inner join rol_persona on rol.id=rol_persona.id_rol WHERE id_persona=?"
					);
			stmt.setInt(1, per.getId());
			rs= stmt.executeQuery();
			if(rs!=null) {
				while(rs.next()) {
					Rol r=new Rol();
					r.setId(rs.getInt("id"));
					r.setDescripcion(rs.getString("descripcion"));
					per.addRol(r);
				}
			}
			
		} catch (SQLException e) {
			throw new DataAccessException("Error en DataRol.setRoles", e);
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
	
	public void add(Rol rol) {
		PreparedStatement stmt= null;
		ResultSet keyResultSet=null;
		try {
			stmt=DbConnector.getInstancia().getConn().
					prepareStatement(
							"INSERT into rol(descripcion) values(?)",
							PreparedStatement.RETURN_GENERATED_KEYS
							);
			stmt.setString(1, rol.getDescripcion());
			stmt.executeUpdate();
			
			keyResultSet=stmt.getGeneratedKeys();
            if(keyResultSet!=null && keyResultSet.next()){
                rol.setId(keyResultSet.getInt(1));
            }

			
		} catch (SQLException e) {
            throw new DataAccessException("Error en DataRol.add", e);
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
	
	public void update(Rol rol) {
		PreparedStatement stmt= null;
		try {
			stmt=DbConnector.getInstancia().getConn().
					prepareStatement(
							"UPDATE rol set descripcion=? WHERE id=?");
			stmt.setString(1, rol.getDescripcion());
			stmt.setInt(2, rol.getId());
			stmt.executeUpdate();
		} catch (SQLException e) {
            throw new DataAccessException("Error en DataRol.update", e);
		} finally {
            try {
                if(stmt!=null)stmt.close();
                DbConnector.getInstancia().releaseConn();
            } catch (SQLException e) {
            	e.printStackTrace();
            }
		}
	}
	
	public boolean remove(Rol rol) {
		PreparedStatement stmt= null;
		try {
			stmt=DbConnector.getInstancia().getConn().
					prepareStatement("DELETE FROM rol WHERE id=?");
			stmt.setInt(1, rol.getId());
			stmt.executeUpdate();
			return true;
		} catch (SQLIntegrityConstraintViolationException e) {
            return false;
		} catch (SQLException e) {
            throw new DataAccessException("Error en DataRol.remove", e);
		} finally {
            try {
                if(stmt!=null)stmt.close();
                DbConnector.getInstancia().releaseConn();
            } catch (SQLException e) {
            	e.printStackTrace();
            }
		}
	}
	
	public boolean actualizarRolesDePersona(Persona p) {
	    PreparedStatement borrar = null;
	    PreparedStatement insertar = null;
	    Connection conn = null;
	    try {
	        conn = DbConnector.getInstancia().getConn();
	        conn.setAutoCommit(false);

	        borrar = conn.prepareStatement("DELETE FROM rol_persona WHERE id_persona = ?");
	        borrar.setInt(1, p.getId());
	        borrar.executeUpdate();

	        insertar = conn.prepareStatement("INSERT INTO rol_persona(id_persona, id_rol) VALUES (?, ?)");
	        for (Rol r : p.getAllRoles().values()) {
	            insertar.setInt(1, p.getId());
	            insertar.setInt(2, r.getId());
	            insertar.addBatch();
	        }
	        insertar.executeBatch();

	        conn.commit();
	        return true;
	    } catch (SQLException e) {
	        DbConnector.deshacer(conn);
	        throw new DataAccessException("Error en DataRol.actualizarRolesDePersona", e);
	    } finally {
	        try {
	            if (borrar != null) borrar.close();
	            if (insertar != null) insertar.close();
	            if (conn != null) conn.setAutoCommit(true);
	               DbConnector.getInstancia().releaseConn();
	        } catch (SQLException e) {
	            e.printStackTrace();
	        }
	    }
	}
	
	public void setRolesDePersona(Persona p) {

	    PreparedStatement stmt = null;
	    Connection conn = null;

	    try {
	        conn = DbConnector.getInstancia().getConn();
	        conn.setAutoCommit(false); // 

	        stmt = conn.prepareStatement(
	            "INSERT INTO rol_persona VALUES (?, ?)"
	        );

	        stmt.setInt(1, p.getId());

	        for (Rol r : p.getAllRoles().values()) {
	            stmt.setInt(2, r.getId());
	            stmt.addBatch(); 
	        }

	        stmt.executeBatch(); 
	        conn.commit();       

	    } catch (SQLException e) {
	        DbConnector.deshacer(conn);
	        throw new DataAccessException("Error en DataRol.setRolesDePersona", e);
	    } finally {
	        try {
	            if (stmt != null) stmt.close();
	            if (conn != null) conn.setAutoCommit(true);
	               DbConnector.getInstancia().releaseConn();
	        } catch (SQLException e) {
	            e.printStackTrace();
	        }
	    }
	}
}