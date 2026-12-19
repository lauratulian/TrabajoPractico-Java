package logic;

import java.util.LinkedList;

import data.DataEditorial;
import entities.Editorial;
import entities.Libro;

public class EditorialLogic {

	private DataEditorial dataEditorial=new DataEditorial();
	
    public LinkedList<Editorial> getAll()
    {
        return this.dataEditorial.getAll();
    }
	
    public Editorial getById(Editorial editorialToSearch)
    {
        return this.dataEditorial.getById(editorialToSearch);
    }
    
    public Editorial getByDesc(String descripcionToSearch)
    {
        return this.dataEditorial.getByDesc(descripcionToSearch);
    }
    
	public void add(Editorial editorial) {

		this.dataEditorial.add(editorial);
	}
	
	public void update(Editorial editorial) 
	{
		this.dataEditorial.update(editorial);
	}
	
	/** Las activas, para formularios y filtros. */
	public LinkedList<Editorial> getActivos() {
		return this.dataEditorial.getActivos();
	}

	/**
	 * Regla de negocio: no se puede dar de baja si tiene libros activos,
	 * porque esos libros quedarían en el catálogo con un dato dado de baja.
	 * Devuelve la cantidad de libros que lo impiden (0 = se dio de baja).
	 */
	public int darDeBaja(int id) {
		int libros = this.dataEditorial.contarLibrosActivos(id);
		if (libros == 0) {
			this.dataEditorial.cambiarActivo(id, false);
		}
		return libros;
	}

	public void reactivar(int id) {
		this.dataEditorial.cambiarActivo(id, true);
	}
	
	public boolean existeDescripcion(String descripcion, int idExcluir) {
		Editorial encontrado = this.dataEditorial.getByDesc(descripcion);
		return encontrado != null && encontrado.getId() != idExcluir;
	}
	
	public void setEditorialLibro (Editorial edit, Libro lib) {
		this.dataEditorial.setEditorialLibro(edit, lib);
	}

}

