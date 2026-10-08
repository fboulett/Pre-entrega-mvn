package tienda_pre_entrega.demo.pedidos;

import tienda_pre_entrega.demo.productos.Producto;

public class LineaPedido {

	private final Producto producto;
	private final int cantidad;

	public LineaPedido(Producto producto, int cantidad) {
		if (producto == null) {
			throw new IllegalArgumentException("El producto de la línea no puede ser null.");
		}
		if (cantidad <= 0) {
			throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
		}
		this.producto = producto;
		this.cantidad = cantidad;
	}

	public Producto getProducto() {
		return producto;
	}

	public int getCantidad() {
		return cantidad;
	}

	public double calcularSubtotal() {
		return producto.getPrecio() * cantidad;
	}
}
