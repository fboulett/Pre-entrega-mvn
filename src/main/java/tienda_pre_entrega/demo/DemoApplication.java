package tienda_pre_entrega.demo;

import java.util.Scanner;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import tienda_pre_entrega.demo.excepciones.StockInsuficienteException;
import tienda_pre_entrega.demo.pedidos.Pedido;
import tienda_pre_entrega.demo.pedidos.PedidoService;
import tienda_pre_entrega.demo.productos.Bebida;
import tienda_pre_entrega.demo.productos.Comida;
import tienda_pre_entrega.demo.productos.Producto;
import tienda_pre_entrega.demo.productos.ProductoService;

@SpringBootApplication
public class DemoApplication implements CommandLineRunner {

	private final ProductoService productoService;
	private final PedidoService pedidoService;

	public DemoApplication(ProductoService productoService, PedidoService pedidoService) {
		this.productoService = productoService;
		this.pedidoService = pedidoService;
	}

	public static void main(String[] args) {
		SpringApplication.run(DemoApplication.class, args);
	}

	@Override
	public void run(String... args) {
		try (Scanner scanner = new Scanner(System.in)) {
			boolean ejecutando = true;
			while (ejecutando) {
				mostrarMenu();
				if (!scanner.hasNextLine()) {
					break;
				}
				String opcion = scanner.nextLine().trim();
				try {
					switch (opcion) {
						case "1" -> agregarProducto(scanner);
						case "2" -> productoService.listarProductos();
						case "3" -> buscarOActualizarProducto(scanner);
						case "4" -> eliminarProducto(scanner);
						case "5" -> crearPedido(scanner);
						case "6" -> pedidoService.listarPedidos();
						case "7" -> {
							System.out.println("Hasta luego.");
							ejecutando = false;
						}
						default -> System.out.println("Opción no válida. Elige un número del 1 al 7.");
					}
				} catch (NumberFormatException e) {
					System.out.println("Entrada numérica no válida. Inténtalo de nuevo.");
				} catch (IllegalArgumentException e) {
					System.out.println("No se pudo completar la operación: " + e.getMessage());
				}
				System.out.println();
			}
		}
	}

	private void mostrarMenu() {
		System.out.println("=== Gestión de productos y pedidos ===");
		System.out.println("1. Agregar producto");
		System.out.println("2. Listar productos");
		System.out.println("3. Buscar/Actualizar producto");
		System.out.println("4. Eliminar producto");
		System.out.println("5. Crear pedido");
		System.out.println("6. Listar pedidos");
		System.out.println("7. Salir");
		System.out.print("Selecciona una opción: ");
	}

	private void agregarProducto(Scanner scanner) {
		System.out.println("Tipo de producto: 1. Genérico  2. Bebida  3. Comida");
		int tipo = leerEntero(scanner, "Selecciona el tipo: ");
		if (tipo < 1 || tipo > 3) {
			System.out.println("Tipo de producto no válido.");
			return;
		}

		System.out.print("Nombre: ");
		String nombre = leerTexto(scanner);
		double precio = leerDoubleNoNegativo(scanner, "Precio: ");
		int stock = leerEnteroNoNegativo(scanner, "Stock: ");
		Producto producto;
		if (tipo == 2) {
			double volumen = leerDoubleNoNegativo(scanner, "Volumen en litros: ");
			producto = new Bebida(nombre, precio, stock, volumen);
		} else if (tipo == 3) {
			System.out.print("Fecha de vencimiento: ");
			producto = new Comida(nombre, precio, stock, leerTexto(scanner));
		} else {
			producto = new Producto(nombre, precio, stock);
		}
		productoService.agregarProducto(producto);
		System.out.println("Producto agregado con ID " + producto.getId() + ".");
	}

	private void buscarOActualizarProducto(Scanner scanner) {
		System.out.println("Buscar por: 1. ID  2. Nombre");
		int criterio = leerEntero(scanner, "Selecciona una opción: ");
		Producto producto;
		if (criterio == 1) {
			producto = productoService.buscarPorId(leerEntero(scanner, "ID del producto: "));
		} else if (criterio == 2) {
			System.out.print("Nombre del producto: ");
			producto = productoService.buscarPorNombre(leerTexto(scanner));
		} else {
			System.out.println("Criterio de búsqueda no válido.");
			return;
		}
		if (producto == null) {
			System.out.println("No se encontró el producto.");
			return;
		}

		producto.mostrarInfo();
		System.out.println("Actualizar: 1. Precio  2. Stock");
		int campo = leerEntero(scanner, "Selecciona una opción: ");
		boolean actualizado;
		if (campo == 1) {
			actualizado = productoService.actualizarProducto(producto.getId(),
					leerDoubleNoNegativo(scanner, "Nuevo precio: "), null);
		} else if (campo == 2) {
			actualizado = productoService.actualizarProducto(producto.getId(), null,
					leerEnteroNoNegativo(scanner, "Nuevo stock: "));
		} else {
			System.out.println("Campo no válido.");
			return;
		}
		System.out.println(actualizado ? "Producto actualizado." : "No se pudo actualizar el producto.");
	}

	private void eliminarProducto(Scanner scanner) {
		int id = leerEntero(scanner, "ID del producto que deseas eliminar: ");
		Producto producto = productoService.buscarPorId(id);
		if (producto == null) {
			System.out.println("No se encontró el producto.");
			return;
		}
		producto.mostrarInfo();
		System.out.print("¿Confirmas la eliminación? (s/n): ");
		boolean confirmar = "s".equalsIgnoreCase(leerTexto(scanner));
		System.out.println(productoService.eliminarProducto(id, confirmar)
				? "Producto eliminado."
				: "Eliminación cancelada.");
	}

	private void crearPedido(Scanner scanner) {
		try {
			Pedido pedido = pedidoService.crearPedido(scanner, productoService);
			if (pedido != null) {
				System.out.println("Pedido creado correctamente.");
				pedido.mostrarPedido();
			}
		} catch (StockInsuficienteException e) {
			System.out.println("No se pudo crear el pedido: " + e.getMessage());
		}
	}

	private int leerEntero(Scanner scanner, String mensaje) {
		while (true) {
			System.out.print(mensaje);
			try {
				return Integer.parseInt(leerTexto(scanner));
			} catch (NumberFormatException e) {
				System.out.println("Escribe un número entero válido.");
			}
		}
	}

	private int leerEnteroNoNegativo(Scanner scanner, String mensaje) {
		while (true) {
			int valor = leerEntero(scanner, mensaje);
			if (valor >= 0) {
				return valor;
			}
			System.out.println("El valor no puede ser negativo.");
		}
	}

	private double leerDoubleNoNegativo(Scanner scanner, String mensaje) {
		while (true) {
			System.out.print(mensaje);
			try {
				double valor = Double.parseDouble(leerTexto(scanner));
				if (Double.isFinite(valor) && valor >= 0) {
					return valor;
				}
				System.out.println("El valor debe ser un número finito no negativo.");
			} catch (NumberFormatException e) {
				System.out.println("Escribe un número válido.");
			}
		}
	}

	private String leerTexto(Scanner scanner) {
		if (!scanner.hasNextLine()) {
			throw new IllegalArgumentException("No hay más datos de entrada.");
		}
		return scanner.nextLine().trim();
	}
}
