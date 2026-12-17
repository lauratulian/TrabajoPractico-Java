package logic;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import entities.Rol;

class RolLogicTest {

	private final RolLogic rolLogic = new RolLogic();

	@Test
	void usuarioAvanzadoYClienteSonRolesDelSistema() {
		assertTrue(rolLogic.esRolDelSistema(RolLogic.ROL_ADMIN));
		assertTrue(rolLogic.esRolDelSistema(RolLogic.ROL_CLIENTE));
		assertFalse(rolLogic.esRolDelSistema(3));
	}

	@Test
	void noSePuedenEliminarLosRolesDelSistema() {
		Rol admin = new Rol();
		admin.setId(RolLogic.ROL_ADMIN);
		Rol cliente = new Rol();
		cliente.setId(RolLogic.ROL_CLIENTE);

		assertFalse(rolLogic.delete(admin));
		assertFalse(rolLogic.delete(cliente));
	}
}