package logic;

public class CompraException extends Exception {
	private static final long serialVersionUID = 1L;

	public CompraException(String mensaje) {
		super(mensaje);
	}
	
	public CompraException(String mensaje, Throwable causa) {
		super(mensaje, causa);
	}
}