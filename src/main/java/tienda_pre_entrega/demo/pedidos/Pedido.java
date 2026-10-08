package tienda_pre_entrega.demo.pedidos;

import java.util.ArrayList;
import java.util.List;

public class Pedido {

	private static int contadorIds;

	private final int id;
	private final ArrayList<LineaPedido> lineas = new ArrayList<>();

	public Pedido() {
		this.id = ++contadorIds;
	}

	public int getId() {
		return id;
	}

	public List<LineaPedido> getLineas() {
		return List.copyOf(lineas);
	}

	public void agregarLinea(LineaPedido linea) {
		if (linea == null) {
			throw new IllegalArgumentException("La línea del pedido no puede ser null.");
		}
		lineas.add(linea);
	}

	public double calcularTotal() {
		double total = 0;
		for (LineaPedido linea : lineas) {
			total += linea.calcularSubtotal();
		}
		return total;
	}

	public void mostrarPedido() {
		System.out.println("=== Pedido " + id + " ===");
		for (LineaPedido linea : lineas) {
			System.out.printf("%s | Cantidad: %d | Subtotal: %.2f%n",
					linea.getProducto().getNombre(), linea.getCantidad(), linea.calcularSubtotal());
		}
		System.out.printf("Total: %.2f%n", calcularTotal());
	}
}
