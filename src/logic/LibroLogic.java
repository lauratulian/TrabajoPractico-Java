package logic;

import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import data.DataLibro;
import entities.Autor;
import entities.Categoria;
import entities.Editorial;
import entities.FiltroLibros;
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

    public LinkedList<Libro> buscar(FiltroLibros filtro)
    {
        return this.dataLibro.buscar(filtro);
    }

    /** true si el texto es un link http o https que entra en la columna imagen. */
    public boolean esLinkDeImagenValido(String link)
    {
        return link != null && link.length() <= 255
                && (link.startsWith("http://") || link.startsWith("https://"));
    }

    /**
     * Busca en Open Library la tapa de cada libro que no tiene imagen y guarda el link.
     * Devuelve {tapas encontradas, libros sin imagen}.
     */
    public int[] completarTapas(BuscadorTapas buscador)
    {
        List<Libro> sinImagen = this.dataLibro.getAll().stream()
                .filter(l -> l.getImagen() == null || l.getImagen().isEmpty())
                .collect(Collectors.toList());

        // 1. Las búsquedas en internet van en paralelo (cada una tarda alrededor de un segundo)
        List<CompletableFuture<String>> busquedas = sinImagen.stream()
                .map(l -> CompletableFuture.supplyAsync(() -> buscador.buscar(l.getTitulo(),
                        l.getAutor() != null ? l.getAutor().getDescripcion() : null)))
                .collect(Collectors.toList());

        // 2. Los cambios en la base se guardan de a uno, en este mismo hilo
        int encontradas = 0;
        for (int i = 0; i < sinImagen.size(); i++) {
            String url = busquedas.get(i).join();
            if (url != null) {
                this.dataLibro.actualizarImagen(sinImagen.get(i).getId(), url);
                encontradas++;
            }
        }
        return new int[] { encontradas, sinImagen.size() };
    }
}