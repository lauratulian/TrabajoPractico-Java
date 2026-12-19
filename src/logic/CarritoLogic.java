package logic;

import java.util.Iterator;
import java.util.LinkedList;

import entities.ItemCarrito;
import entities.Libro;

public class CarritoLogic {

	private LibroLogic libroLogic;

	public CarritoLogic() {
		this(new LibroLogic());
	}

	public CarritoLogic(LibroLogic libroLogic) {
		this.libroLogic = libroLogic;
	}

	public String agregar(LinkedList<ItemCarrito> carrito, int idLibro, int cantidad) {
		if (cantidad <= 0) {
			return "La cantidad tiene que ser mayor a 0.";
		}
		Libro libro = libroLogic.getById(idLibro);
		if (libro == null) {
			return "El libro no existe.";
		}
		if (!libro.isActivo()) {
			return "Ese libro ya no está disponible.";
		}

		ItemCarrito item = buscar(carrito, idLibro);
		int cantidadFinal = (item == null) ? cantidad : item.getCantidad() + cantidad;

		if (cantidadFinal > libro.getStock()) {
			return "No hay stock suficiente de \"" + libro.getTitulo() + "\". Disponibles: " + libro.getStock() + ".";
		}

		if (item == null) {
			carrito.add(new ItemCarrito(libro, cantidad));
		} else {
			item.setLibro(libro);
			item.setCantidad(cantidadFinal);
		}
		return null;
	}

	public String cambiarCantidad(LinkedList<ItemCarrito> carrito, int idLibro, int cantidad) {
		ItemCarrito item = buscar(carrito, idLibro);
		if (item == null) {
			return "Ese libro no está en el carrito.";
		}
		if (cantidad <= 0) {
			carrito.remove(item);
			return null;
		}
		Libro libro = libroLogic.getById(idLibro);
		if (libro == null || !libro.isActivo()) {
			carrito.remove(item);
			return "El libro ya no está disponible.";
		}
		if (cantidad > libro.getStock()) {
			return "No hay stock suficiente de \"" + libro.getTitulo() + "\". Disponibles: " + libro.getStock() + ".";
		}
		item.setLibro(libro);
		item.setCantidad(cantidad);
		return null;
	}

	public String actualizarPreciosYStock(LinkedList<ItemCarrito> carrito) {
		StringBuilder avisos = new StringBuilder();
		Iterator<ItemCarrito> it = carrito.iterator();
		while (it.hasNext()) {
			ItemCarrito item = it.next();
			Libro libro = libroLogic.getById(item.getLibro().getId());
			if (libro == null || !libro.isActivo() || libro.getStock() == 0) {
				it.remove();
				avisos.append("\"").append(item.getLibro().getTitulo()).append("\" se quitó porque ya no está disponible. ");
				continue;
			}
			if (item.getCantidad() > libro.getStock()) {
				item.setCantidad(libro.getStock());
				avisos.append("De \"").append(libro.getTitulo()).append("\" solo quedan ")
						.append(libro.getStock()).append(". ");
			}
			item.setLibro(libro);
		}
		return avisos.length() == 0 ? null : avisos.toString().trim();
	}

	public void quitar(LinkedList<ItemCarrito> carrito, int idLibro) {
		carrito.removeIf(i -> i.getLibro().getId() == idLibro);
	}

	public double getTotal(LinkedList<ItemCarrito> carrito) {
		double total = 0;
		for (ItemCarrito i : carrito) {
			total += i.getSubtotal();
		}
		return total;
	}

	public int getCantidadTotal(LinkedList<ItemCarrito> carrito) {
		int cantidad = 0;
		for (ItemCarrito i : carrito) {
			cantidad += i.getCantidad();
		}
		return cantidad;
	}

	private ItemCarrito buscar(LinkedList<ItemCarrito> carrito, int idLibro) {
		for (ItemCarrito i : carrito) {
			if (i.getLibro().getId() == idLibro) {
				return i;
			}
		}
		return null;
	}
}