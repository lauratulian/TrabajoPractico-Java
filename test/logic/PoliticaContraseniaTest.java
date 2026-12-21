package logic;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class PoliticaContraseniaTest {

	@Test
	void aceptaUnaContraseniaConLetrasYNumeros() {
		assertNull(PoliticaContrasenia.validar("libros2026"));
	}

	@Test
	void aceptaLetrasConTildeYEnie() {
		assertNull(PoliticaContrasenia.validar("ñandú12345"));
	}

	@Test
	void rechazaMenosDeOchoCaracteres() {
		assertNotNull(PoliticaContrasenia.validar("abc123"));
	}

	@Test
	void rechazaSoloLetras() {
		assertNotNull(PoliticaContrasenia.validar("solamenteletras"));
	}

	@Test
	void rechazaSoloNumeros() {
		assertNotNull(PoliticaContrasenia.validar("1234567890"));
	}

	@Test
	void rechazaNull() {
		assertNotNull(PoliticaContrasenia.validar(null));
	}

	@Test
	void rechazaMasDeSesentaYCuatroCaracteres() {
		assertNotNull(PoliticaContrasenia.validar("a1".repeat(33)));
	}
}