package logic;

import java.util.LinkedList;

import data.DataLibro;
import entities.Autor;
import entities.Categoria;
import entities.Editorial;
import entities.Libro;

public class LibroLogic {
	
	private DataLibro dataLibro=new DataLibro();
	
    public LinkedList<Libro> getAll()
    {
        return this.dataLibro.getAll();
    }
	
    public Libro getById(int libroToSearch)
    {
        return this.dataLibro.getById(libroToSearch);
    }
    
    public Libro getByTitulo(String descripcionToSearch)
    {
        return this.dataLibro.getByTitulo(descripcionToSearch);
    }
    
    public LinkedList<Libro> getByCategoria(Categoria categoria)
    {
        return this.dataLibro.getByCategoria(categoria);
    }
    
    public LinkedList<Libro> getByEditorial(Editorial editorial)
    {
        return this.dataLibro.getByEditorial(editorial);
    }
    
    public LinkedList<Libro> getByAutor(Autor autor)
    {
        return this.dataLibro.getByAutor(autor);
    }
     
	public void add(Libro libro) 
	{
		this.dataLibro.add(libro);
	}
	
	public void update(Libro libro) 
	{
		this.dataLibro.update(libro);
	}
	
	public boolean delete(Libro libro)
    {
         return this.dataLibro.remove(libro);
    }
	
    public LinkedList<Libro> getNovedades()
    {
        return this.dataLibro.getNovedades(8);
    }
}
