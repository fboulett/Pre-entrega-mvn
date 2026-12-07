package tienda_pre_entrega.demo.excepciones;

import tienda_pre_entrega.demo.productos.Producto;

public class StockInsuficienteException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public StockInsuficienteException(Producto producto, int stockDisponible, long cantidadSolicitada) {
		super("Stock insuficiente para '" + producto.getNombre() + "': disponible "
				+ stockDisponible + ", solicitado " + cantidadSolicitada + ".");
	}
}
