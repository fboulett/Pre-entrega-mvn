package tienda_pre_entrega.demo.pedidos;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

import org.springframework.stereotype.Service;

import tienda_pre_entrega.demo.excepciones.StockInsuficienteException;
import tienda_pre_entrega.demo.productos.Producto;
import tienda_pre_entrega.demo.productos.ProductoService;

@Service
public class PedidoService {

	private final ArrayList<Pedido> pedidos = new ArrayList<>();

	public Pedido crearPedido(Scanner scanner, ProductoService productoService)
			throws StockInsuficienteException {
		int cantidadLineas = leerEnteroPositivo(scanner, "¿Cuántos productos deseas agregar al pedido? ");
		Pedido pedido = new Pedido();
		Map<Integer, Long> cantidadesPorProducto = new HashMap<>();

		for (int i = 0; i < cantidadLineas; i++) {
			System.out.println("Producto " + (i + 1) + " de " + cantidadLineas);
			Producto producto = buscarProducto(scanner, productoService);
			int cantidad = leerEnteroPositivo(scanner, "Cantidad: ");
			long cantidadAcumulada = cantidadesPorProducto.getOrDefault(producto.getId(), 0L) + cantidad;
			if (cantidadAcumulada > producto.getStock()) {
				throw new StockInsuficienteException(producto, producto.getStock(), cantidadAcumulada);
			}
			cantidadesPorProducto.put(producto.getId(), cantidadAcumulada);
			pedido.agregarLinea(new LineaPedido(producto, cantidad));
		}

		pedido.mostrarPedido();
		System.out.print("¿Confirmas el pedido y el descuento de stock? (s/n): ");
		if (!scanner.hasNextLine() || !"s".equalsIgnoreCase(scanner.nextLine().trim())) {
			System.out.println("Pedido cancelado; no se modificó el stock.");
			return null;
		}

		// El stock solo se descuenta después de validar todas las líneas y confirmar el pedido.
		for (Map.Entry<Integer, Long> entrada : cantidadesPorProducto.entrySet()) {
			Producto producto = productoService.buscarPorId(entrada.getKey());
			producto.setStock(producto.getStock() - entrada.getValue().intValue());
		}
		pedidos.add(pedido);
		return pedido;
	}

	public void listarPedidos() {
		if (pedidos.isEmpty()) {
			System.out.println("No hay pedidos registrados.");
			return;
		}
		System.out.println("=== Pedidos ===");
		for (Pedido pedido : pedidos) {
			System.out.printf("Pedido %d | Total: %.2f%n", pedido.getId(), pedido.calcularTotal());
		}
	}

	private Producto buscarProducto(Scanner scanner, ProductoService productoService) {
		while (true) {
			int id = leerEntero(scanner, "ID del producto: ");
			Producto producto = productoService.buscarPorId(id);
			if (producto == null) {
				System.out.println("No existe un producto con ese ID.");
			} else {
				return producto;
			}
		}
	}

	private int leerEnteroPositivo(Scanner scanner, String mensaje) {
		while (true) {
			int valor = leerEntero(scanner, mensaje);
			if (valor > 0) {
				return valor;
			}
			System.out.println("La cantidad debe ser mayor que cero.");
		}
	}

	private int leerEntero(Scanner scanner, String mensaje) {
		while (true) {
			System.out.print(mensaje);
			if (!scanner.hasNextLine()) {
				throw new IllegalArgumentException("Se terminó la entrada durante la creación del pedido.");
			}
			try {
				return Integer.parseInt(scanner.nextLine().trim());
			} catch (NumberFormatException e) {
				System.out.println("Escribe un número entero válido.");
			}
		}
	}
}
