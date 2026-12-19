package logic;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import entities.Autor;
import entities.ItemCarrito;
import entities.Libro;

class CarritoLogicTest {

	private Map<Integer, Libro> libros;
	private CarritoLogic carritoLogic;
	private LinkedList<ItemCarrito> carrito;

	@BeforeEach
	void preparar() {
		libros = new HashMap<>();
		libros.put(1, crearLibro(1, "Rayuela", 25000, 10));
		libros.put(2, crearLibro(2, "Clean Code", 45000, 3));

		LibroLogic libroLogicFalso = new LibroLogic() {
			@Override
			public Libro getById(int id) {
				Libro original = libros.get(id);
				return (original == null) ? null : copiar(original);
			}
		};

		carritoLogic = new CarritoLogic(libroLogicFalso);
		carrito = new LinkedList<>();
	}

	@Test
	void agregarUnLibroNuevo() {
		String error = carritoLogic.agregar(carrito, 1, 2);

		assertNull(error);
		assertEquals(1, carrito.size());
		assertEquals(2, carrito.getFirst().getCantidad());
	}

	@Test
	void agregarElMismoLibroSumaLaCantidad() {
		carritoLogic.agregar(carrito, 1, 2);
		carritoLogic.agregar(carrito, 1, 3);

		assertEquals(1, carrito.size());
		assertEquals(5, carrito.getFirst().getCantidad());
	}

	@Test
	void noSePuedeAgregarMasQueElStock() {
		String error = carritoLogic.agregar(carrito, 2, 4);

		assertNotNull(error);
		assertTrue(error.contains("Disponibles: 3"));
		assertTrue(carrito.isEmpty());
	}

	@Test
	void laSumaConLoQueYaHayTampocoPuedeSuperarElStock() {
		carritoLogic.agregar(carrito, 2, 2);
		String error = carritoLogic.agregar(carrito, 2, 2);

		assertNotNull(error);
		assertEquals(2, carrito.getFirst().getCantidad());
	}

	@Test
	void noSePuedeAgregarCantidadCero() {
		assertNotNull(carritoLogic.agregar(carrito, 1, 0));
		assertTrue(carrito.isEmpty());
	}

	@Test
	void noSePuedeAgregarUnLibroQueNoExiste() {
		assertEquals("El libro no existe.", carritoLogic.agregar(carrito, 99, 1));
	}

	@Test
	void noSePuedeAgregarUnLibroDadoDeBaja() {
		libros.get(1).setActivo(false);

		assertEquals("Ese libro ya no está disponible.", carritoLogic.agregar(carrito, 1, 1));
		assertTrue(carrito.isEmpty());
	}

	@Test
	void unLibroDadoDeBajaSeQuitaDelCarrito() {
		carritoLogic.agregar(carrito, 1, 2);
		libros.get(1).setActivo(false);

		String aviso = carritoLogic.actualizarPreciosYStock(carrito);

		assertTrue(carrito.isEmpty());
		assertTrue(aviso.contains("Rayuela"));
	}

	@Test
	void cambiarLaCantidadACeroQuitaElLibro() {
		carritoLogic.agregar(carrito, 1, 2);

		assertNull(carritoLogic.cambiarCantidad(carrito, 1, 0));
		assertTrue(carrito.isEmpty());
	}

	@Test
	void totalYCantidadDelCarrito() {
		carritoLogic.agregar(carrito, 1, 2);
		carritoLogic.agregar(carrito, 2, 1);

		assertEquals(95000, carritoLogic.getTotal(carrito), 0.001);
		assertEquals(3, carritoLogic.getCantidadTotal(carrito));
	}

	@Test
	void quitarUnLibro() {
		carritoLogic.agregar(carrito, 1, 1);
		carritoLogic.agregar(carrito, 2, 1);

		carritoLogic.quitar(carrito, 1);

		assertEquals(1, carrito.size());
		assertEquals("Clean Code", carrito.getFirst().getLibro().getTitulo());
	}

	@Test
	void siCambiaElPrecioElCarritoUsaElNuevo() {
		carritoLogic.agregar(carrito, 1, 2);
		libros.get(1).setPrecio(30000);

		assertNull(carritoLogic.actualizarPreciosYStock(carrito));
		assertEquals(60000, carritoLogic.getTotal(carrito), 0.001);
	}

	@Test
	void siBajaElStockSeAjustaLaCantidadYAvisa() {
		carritoLogic.agregar(carrito, 1, 5);
		libros.get(1).setStock(2);

		String aviso = carritoLogic.actualizarPreciosYStock(carrito);

		assertNotNull(aviso);
		assertEquals(2, carrito.getFirst().getCantidad());
	}

	@Test
	void siSeAgotaElLibroSeQuitaDelCarrito() {
		carritoLogic.agregar(carrito, 2, 1);
		libros.get(2).setStock(0);

		String aviso = carritoLogic.actualizarPreciosYStock(carrito);

		assertTrue(aviso.contains("Clean Code"));
		assertTrue(carrito.isEmpty());
	}

	private Libro crearLibro(int id, String titulo, double precio, int stock) {
		Autor autor = new Autor();
		autor.setDescripcion("Autor de prueba");
		Libro l = new Libro();
		l.setId(id);
		l.setTitulo(titulo);
		l.setPrecio(precio);
		l.setStock(stock);
		l.setAutor(autor);
		return l;
	}

	private Libro copiar(Libro original) {
		Libro copia = crearLibro(original.getId(), original.getTitulo(), original.getPrecio(), original.getStock());
		copia.setActivo(original.isActivo());
		return copia;
	}
}