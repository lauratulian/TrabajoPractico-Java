package logic;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import entities.Libreria;

class LibreriaLogicTest {

	private final LibreriaLogic libreriaLogic = new LibreriaLogic();

	@Test
	void localCompletoEsValido() {
		Libreria l = crear("Trama Centro", "Zeballos 1341, Rosario", "centro@trama.com.ar");

		assertNull(libreriaLogic.validar(l));
	}

	@Test
	void elMailEsOpcional() {
		assertNull(libreriaLogic.validar(crear("Trama Centro", "Zeballos 1341, Rosario", null)));
	}

	@Test
	void nombreYDireccionSonObligatorios() {
		assertNotNull(libreriaLogic.validar(crear("", "Zeballos 1341", null)));
		assertNotNull(libreriaLogic.validar(crear("Trama", "   ", null)));
	}

	@Test
	void mailSinArrobaNoEsValido() {
		assertEquals("El mail no es válido.", libreriaLogic.validar(crear("Trama", "Zeballos 1341", "centro.trama")));
	}

	private Libreria crear(String nombre, String direccion, String mail) {
		Libreria l = new Libreria();
		l.setNombre(nombre);
		l.setDireccion(direccion);
		l.setMail(mail);
		return l;
	}
}