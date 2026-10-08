package tienda_pre_entrega.demo.productos;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class ProductoService {

	private final ArrayList<Producto> productos = new ArrayList<>();

	public void agregarProducto(Producto producto) {
		if (producto == null) {
			throw new IllegalArgumentException("El producto no puede ser null.");
		}
		productos.add(producto);
	}

	public void listarProductos() {
		if (productos.isEmpty()) {
			System.out.println("No hay productos registrados.");
			return;
		}
		System.out.println("=== Productos ===");
		for (Producto producto : productos) {
			producto.mostrarInfo();
		}
	}

	public Producto buscarPorId(int id) {
		for (Producto producto : productos) {
			if (producto.getId() == id) {
				return producto;
			}
		}
		return null;
	}

	public Producto buscarPorNombre(String nombre) {
		if (nombre == null) {
			return null;
		}
		for (Producto producto : productos) {
			if (producto.getNombre().equalsIgnoreCase(nombre.trim())) {
				return producto;
			}
		}
		return null;
	}

	public boolean actualizarProducto(int id, Double precio, Integer stock) {
		Producto producto = buscarPorId(id);
		if (producto == null || (precio == null && stock == null)) {
			return false;
		}
		// Validar todos los cambios antes de aplicar alguno para evitar actualizaciones parciales.
		if (precio != null && (!Double.isFinite(precio) || precio < 0)) {
			throw new IllegalArgumentException("El precio debe ser un número finito no negativo.");
		}
		if (stock != null && stock < 0) {
			throw new IllegalArgumentException("El stock no puede ser negativo.");
		}
		if (precio != null) {
			producto.setPrecio(precio);
		}
		if (stock != null) {
			producto.setStock(stock);
		}
		return true;
	}

	public boolean eliminarProducto(int id, boolean confirmar) {
		if (!confirmar) {
			return false;
		}
		Producto producto = buscarPorId(id);
		return producto != null && productos.remove(producto);
	}

	public List<Producto> obtenerProductos() {
		return List.copyOf(productos);
	}
}
