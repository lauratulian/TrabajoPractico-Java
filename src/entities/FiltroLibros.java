package entities;

public class FiltroLibros {

	public static final String ORDEN_NUEVOS = "nuevos";
	public static final String ORDEN_TITULO = "titulo";
	public static final String ORDEN_PRECIO_MENOR = "precio_menor";
	public static final String ORDEN_PRECIO_MAYOR = "precio_mayor";

	private String texto;
	private int idCategoria;
	private int idAutor;
	private int idEditorial;
	private boolean soloConStock;
	private String orden = ORDEN_NUEVOS;

	public String getTexto() {
		return texto;
	}
	public void setTexto(String texto) {
		this.texto = (texto == null || texto.trim().isEmpty()) ? null : texto.trim();
	}
	public int getIdCategoria() {
		return idCategoria;
	}
	public void setIdCategoria(int idCategoria) {
		this.idCategoria = idCategoria;
	}
	public int getIdAutor() {
		return idAutor;
	}
	public void setIdAutor(int idAutor) {
		this.idAutor = idAutor;
	}
	public int getIdEditorial() {
		return idEditorial;
	}
	public void setIdEditorial(int idEditorial) {
		this.idEditorial = idEditorial;
	}
	public boolean isSoloConStock() {
		return soloConStock;
	}
	public void setSoloConStock(boolean soloConStock) {
		this.soloConStock = soloConStock;
	}
	public String getOrden() {
		return orden;
	}
	public void setOrden(String orden) {
		if (ORDEN_TITULO.equals(orden) || ORDEN_PRECIO_MENOR.equals(orden) || ORDEN_PRECIO_MAYOR.equals(orden)) {
			this.orden = orden;
		} else {
			this.orden = ORDEN_NUEVOS;
		}
	}

	public boolean tieneFiltros() {
		return texto != null || idCategoria > 0 || idAutor > 0 || idEditorial > 0 || soloConStock;
	}
}