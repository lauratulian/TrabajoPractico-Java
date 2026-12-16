package logic;

import java.util.LinkedList;

import data.DataEditorial;
import entities.Categoria;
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
	
	public boolean delete(Editorial editorial)
    {
        return this.dataEditorial.remove(editorial);
    }
	
	public boolean existeDescripcion(String descripcion, int idExcluir) {
		Editorial encontrado = this.dataEditorial.getByDesc(descripcion);
		return encontrado != null && encontrado.getId() != idExcluir;
	}
	
	public void setEditorialLibro (Editorial edit, Libro lib) {
		this.dataEditorial.setEditorialLibro(edit, lib);
	}

}

