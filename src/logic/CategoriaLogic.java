package logic;

import java.util.LinkedList;

import data.DataCategoria;
import entities.Categoria;
import entities.Libro;

public class CategoriaLogic {
	
	private DataCategoria dataCategoria=new DataCategoria();
	
    public LinkedList<Categoria> getAll()
    {
        return this.dataCategoria.getAll();
    }
	
    public Categoria getById(Categoria categoriaToSearch)
    {
        return this.dataCategoria.getById(categoriaToSearch);
    }
    
    public Categoria getByDesc(String descripcionToSearch)
    {
        return this.dataCategoria.getByDesc(descripcionToSearch);
    }
    
	public void add(Categoria categoria) {

		this.dataCategoria.add(categoria);
	}
	
	public void update(Categoria categoria) 
	{
		this.dataCategoria.update(categoria);
	}
	
	/** Las activas, para formularios y filtros. */
	public LinkedList<Categoria> getActivos() {
		return this.dataCategoria.getActivos();
	}

	/**
	 * Regla de negocio: no se puede dar de baja si tiene libros activos,
	 * porque esos libros quedarían en el catálogo con un dato dado de baja.
	 * Devuelve la cantidad de libros que lo impiden (0 = se dio de baja).
	 */
	public int darDeBaja(int id) {
		int libros = this.dataCategoria.contarLibrosActivos(id);
		if (libros == 0) {
			this.dataCategoria.cambiarActivo(id, false);
		}
		return libros;
	}

	public void reactivar(int id) {
		this.dataCategoria.cambiarActivo(id, true);
	}
	
	public boolean existeDescripcion(String descripcion, int idExcluir) {
		Categoria c = this.dataCategoria.getByDesc(descripcion);
		return c != null && c.getId() != idExcluir;
	}
	
	public void setCategoriaLibro (Categoria cat, Libro lib) {
		this.dataCategoria.setCategoriaLibro(cat, lib);
	}
	
    public LinkedList<Categoria> getConLibros()
    {
        return this.dataCategoria.getConLibros();
    }

}
