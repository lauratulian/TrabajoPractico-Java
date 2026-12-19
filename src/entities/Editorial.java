package entities;

public class Editorial {
	private int id;
	private String descripcion;
	private boolean activo = true;
	private int cantidadLibros;
	
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public String getDescripcion() {
		return descripcion;
	}
	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}
	public boolean isActivo() {
		return activo;
	}
	public void setActivo(boolean activo) {
		this.activo = activo;
	}
	/** Cantidad de libros activos (se completa en algunos listados). */
	public int getCantidadLibros() {
		return cantidadLibros;
	}
	public void setCantidadLibros(int cantidadLibros) {
		this.cantidadLibros = cantidadLibros;
	}
	
	@Override
	public String toString() {
		return "Editorial [id=" + id + ", descripcion=" + descripcion + "]";
	}
	
	
	
}
