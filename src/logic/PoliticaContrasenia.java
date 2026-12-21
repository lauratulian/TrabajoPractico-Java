package logic;

public class PoliticaContrasenia {

	public static final int MINIMO = 8;
	public static final int MAXIMO = 64;

	private PoliticaContrasenia() {
	}

	/**
	 * Devuelve null si la contraseña cumple la regla,
	 * o el mensaje que hay que mostrarle al usuario si no la cumple.
	 */
	public static String validar(String contrasenia) {
		if (contrasenia == null || contrasenia.length() < MINIMO) {
			return "La contraseña debe tener al menos " + MINIMO + " caracteres.";
		}
		if (contrasenia.length() > MAXIMO) {
			return "La contraseña no puede tener más de " + MAXIMO + " caracteres.";
		}

		boolean tieneLetra = false;
		boolean tieneNumero = false;
		for (char c : contrasenia.toCharArray()) {
			if (Character.isLetter(c)) {
				tieneLetra = true;
			} else if (Character.isDigit(c)) {
				tieneNumero = true;
			}
		}

		if (!tieneLetra || !tieneNumero) {
			return "La contraseña debe tener al menos una letra y un número.";
		}
		return null;
	}
}