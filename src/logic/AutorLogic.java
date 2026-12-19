package logic;

import java.util.LinkedList;

import data.DataAutor;
import entities.Autor;
import entities.Libro;

public class AutorLogic {

	private DataAutor dataAutor=new DataAutor();
	
    public LinkedList<Autor> getAll()
    {
        return this.dataAutor.getAll();
    }
	
    public Autor getById(Autor autorToSearch)
    {
        return this.dataAutor.getById(autorToSearch);
    }
    
    public Autor getByDesc(String descripcionToSearch)
    {
        return this.dataAutor.getByDesc(descripcionToSearch);
    }
    
	public void add(Autor autor) {

		this.dataAutor.add(autor);
	}
	
	public void update(Autor autor) 
	{
		this.dataAutor.update(autor);
	}
	
	/** Las activas, para formularios y filtros. */
	public LinkedList<Autor> getActivos() {
		return this.dataAutor.getActivos();
	}

	/**
	 * Regla de negocio: no se puede dar de baja si tiene libros activos,
	 * porque esos libros quedarían en el catálogo con un dato dado de baja.
	 * Devuelve la cantidad de libros que lo impiden (0 = se dio de baja).
	 */
	public int darDeBaja(int id) {
		int libros = this.dataAutor.contarLibrosActivos(id);
		if (libros == 0) {
			this.dataAutor.cambiarActivo(id, false);
		}
		return libros;
	}

	public void reactivar(int id) {
		this.dataAutor.cambiarActivo(id, true);
	}
	
	public boolean existeDescripcion(String descripcion, int idExcluir) {
		Autor encontrado = this.dataAutor.getByDesc(descripcion);
		return encontrado != null && encontrado.getId() != idExcluir;
	}
	
	public void setAutorLibro (Autor autor, Libro lib) {
		this.dataAutor.setAutorLibro(autor, lib);
	}
}
