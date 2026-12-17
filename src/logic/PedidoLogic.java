package logic;

import java.util.LinkedList;
import java.util.logging.Level;
import java.util.logging.Logger;

import data.DataAccessException;
import data.DataPedido;
import data.StockInsuficienteException;
import entities.ItemCarrito;
import entities.LibroPedido;
import entities.Pedido;
import entities.Persona;


public class PedidoLogic {

	private static final Logger LOG = Logger.getLogger(PedidoLogic.class.getName());
	private DataPedido dataPedido = new DataPedido();
	private CarritoLogic carritoLogic = new CarritoLogic();
	private PagoSimulado pagoSimulado = new PagoSimulado();

	public Pedido confirmarCompra(Persona cliente, LinkedList<ItemCarrito> carrito, String direccion,
			String metodoPago, String numeroTarjeta, String vencimiento, String codigo) throws CompraException {

		if (carrito == null || carrito.isEmpty()) {
			throw new CompraException("El carrito está vacío.");
		}
		if (direccion == null || direccion.trim().isEmpty()) {
			throw new CompraException("La dirección de envío es obligatoria.");
		}

		Pedido pedido = new Pedido();
		pedido.setCliente(cliente);
		pedido.setDireccionEnvio(direccion.trim());
		pedido.setTotal(carritoLogic.getTotal(carrito));

		for (ItemCarrito i : carrito) {
			LibroPedido item = new LibroPedido();
			item.setLibro(i.getLibro());
			item.setCantidad(i.getCantidad());
			item.setPrecioUnitario(i.getLibro().getPrecio());
			pedido.getItems().add(item);
		}

		pagoSimulado.procesar(pedido, metodoPago, numeroTarjeta, vencimiento, codigo);

		try {
			dataPedido.registrar(pedido);
		} catch (StockInsuficienteException e) {
			throw new CompraException(e.getMessage() + " Actualizá la cantidad en el carrito. No se realizó ningún cobro.");
		} catch (DataAccessException e) {
			LOG.log(Level.SEVERE, "No se pudo registrar el pedido del cliente " + cliente.getId(), e);
			throw new CompraException("No pudimos registrar el pedido. No se realizó ningún cobro. Probá de nuevo en unos minutos.", e);
		}
		return pedido;
	}

	public LinkedList<Pedido> getByCliente(Persona cliente) {
		return dataPedido.getByCliente(cliente.getId());
	}

	public LinkedList<Pedido> getVentas(String estado) {
		if (estado != null && !esEstadoValido(estado)) {
			estado = null;
		}
		return dataPedido.getAll(estado);
	}

	public Pedido getById(int idPedido) {
		return dataPedido.getById(idPedido);
	}

	public String marcarEnviado(int idPedido) {
		Pedido pedido = dataPedido.getById(idPedido);
		if (pedido == null) {
			return "El pedido no existe.";
		}
		if (!Pedido.PENDIENTE.equals(pedido.getEstado())) {
			return "Solo se pueden enviar pedidos pendientes.";
		}
		return dataPedido.cambiarEstado(idPedido, Pedido.PENDIENTE, Pedido.ENVIADO)
				? null : "No se pudo actualizar el pedido.";
	}

	public String confirmarRecepcion(int idPedido, Persona cliente) {
		Pedido pedido = dataPedido.getById(idPedido);
		if (pedido == null || pedido.getCliente().getId() != cliente.getId()) {
			return "El pedido no existe.";
		}
		if (!Pedido.ENVIADO.equals(pedido.getEstado())) {
			return "Solo podés confirmar la recepción de un pedido enviado.";
		}
		return dataPedido.cambiarEstado(idPedido, Pedido.ENVIADO, Pedido.ENTREGADO)
				? null : "No se pudo actualizar el pedido.";
	}

	public String cancelar(int idPedido, Persona quienCancela, boolean esAdmin) {
		Pedido pedido = dataPedido.getById(idPedido);
		if (pedido == null || (!esAdmin && pedido.getCliente().getId() != quienCancela.getId())) {
			return "El pedido no existe.";
		}
		if (!Pedido.PENDIENTE.equals(pedido.getEstado())) {
			return "Solo se pueden cancelar pedidos pendientes.";
		}
		return dataPedido.cancelar(idPedido, Pedido.PENDIENTE)
				? null : "No se pudo cancelar el pedido.";
	}

	public boolean esEstadoValido(String estado) {
		return Pedido.PENDIENTE.equals(estado) || Pedido.ENVIADO.equals(estado)
				|| Pedido.ENTREGADO.equals(estado) || Pedido.CANCELADO.equals(estado);
	}
}