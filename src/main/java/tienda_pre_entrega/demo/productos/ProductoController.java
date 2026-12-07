package tienda_pre_entrega.demo.productos;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {
	private final ProductoService productoService;

	public ProductoController(ProductoService productoService) {
		this.productoService = productoService;
	}

	@GetMapping
	public List<Producto> listar(@RequestParam(required = false) String nombre) {
		if (nombre == null || nombre.isBlank()) {
			return productoService.listarProductos();
		}
		return productoService.buscarPorNombre(nombre);
	}

	@GetMapping("/stock-bajo")
	public List<Producto> listarStockBajo(@RequestParam(defaultValue = "5") int minimo) {
		return productoService.listarStockBajo(minimo);
	}

	@GetMapping("/{id}")
	public Producto buscarPorId(@PathVariable Long id) {
		return productoService.buscarPorId(id);
	}

	@PostMapping
	public ResponseEntity<Producto> crear(@Valid @RequestBody Producto producto) {
		return ResponseEntity.status(HttpStatus.CREATED).body(productoService.agregarProducto(producto));
	}

	@PutMapping("/{id}")
	public Producto actualizar(@PathVariable Long id, @Valid @RequestBody Producto producto) {
		return productoService.actualizarProducto(id, producto);
	}

	@PutMapping("/{id}/precio-stock")
	public Producto actualizarPrecioYStock(@PathVariable Long id,
			@RequestParam(required = false) Double precio,
			@RequestParam(required = false) Integer stock) {
		return productoService.actualizarPrecioYStock(id, precio, stock);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@PathVariable Long id) {
		productoService.eliminarProducto(id);
		return ResponseEntity.noContent().build();
	}
}
