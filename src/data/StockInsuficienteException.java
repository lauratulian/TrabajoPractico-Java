package data;

public class StockInsuficienteException extends Exception {
	private static final long serialVersionUID = 1L;

	private final String titulo;

	public StockInsuficienteException(String titulo) {
		super("No hay stock suficiente de \"" + titulo + "\".");
		this.titulo = titulo;
	}

	public String getTitulo() {
		return titulo;
	}
}