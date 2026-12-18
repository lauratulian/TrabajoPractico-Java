package util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class HashContraseniaTest {

	@Test
	void laContraseniaCorrectaSeVerifica() {
		String hash = HashContrasenia.generar("cliente123");
		assertTrue(HashContrasenia.verificar("cliente123", hash));
	}

	@Test
	void unaContraseniaIncorrectaNoSeVerifica() {
		String hash = HashContrasenia.generar("cliente123");
		assertFalse(HashContrasenia.verificar("cliente124", hash));
		assertFalse(HashContrasenia.verificar("", hash));
	}

	@Test
	void laMismaContraseniaGeneraHashesDistintosPorLaSal() {
		assertNotEquals(HashContrasenia.generar("admin123"), HashContrasenia.generar("admin123"));
	}

	@Test
	void elHashGuardaAlgoritmoIteracionesSalYHash() {
		String[] partes = HashContrasenia.generar("admin123").split("\\$");
		assertEquals(4, partes.length);
		assertEquals("pbkdf2", partes[0]);
		assertEquals("600000", partes[1]);
	}

	@Test
	void funcionanLasContraseniasConTildesYEnie() {
		String hash = HashContrasenia.generar("contraseña-pingüino");
		assertTrue(HashContrasenia.verificar("contraseña-pingüino", hash));
		assertFalse(HashContrasenia.verificar("contrasena-pinguino", hash));
	}

	@Test
	void aceptaElFormatoViejoSha256YPideActualizarlo() {
		String viejo = "240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9"; // SHA-256 de admin123
		assertTrue(HashContrasenia.verificar("admin123", viejo));
		assertFalse(HashContrasenia.verificar("otra", viejo));
		assertTrue(HashContrasenia.necesitaActualizarse(viejo));
		assertFalse(HashContrasenia.necesitaActualizarse(HashContrasenia.generar("admin123")));
	}

	@Test
	void unHashRotoOVacioNoSeVerifica() {
		assertFalse(HashContrasenia.verificar("admin123", null));
		assertFalse(HashContrasenia.verificar(null, HashContrasenia.generar("admin123")));
		assertFalse(HashContrasenia.verificar("admin123", "pbkdf2$600000$no-es-base64$xx"));
		assertFalse(HashContrasenia.verificar("admin123", "cualquier cosa"));
	}
}