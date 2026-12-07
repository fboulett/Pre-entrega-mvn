package tienda_pre_entrega.demo.productos;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tienda_pre_entrega.demo.categorias.Categoria;
import tienda_pre_entrega.demo.categorias.CategoriaRepository;
import tienda_pre_entrega.demo.excepciones.CategoriaNoEncontradaException;
import tienda_pre_entrega.demo.excepciones.ProductoNoEncontradoException;

@Service
@Transactional
public class ProductoService {
	private final ProductoRepository productoRepository;
	private final CategoriaRepository categoriaRepository;

	public ProductoService(ProductoRepository productoRepository, CategoriaRepository categoriaRepository) {
		this.productoRepository = productoRepository;
		this.categoriaRepository = categoriaRepository;
	}

	public List<Producto> listarProductos() {
		return productoRepository.findAll();
	}

	public Producto buscarPorId(Long id) {
		return productoRepository.findById(id)
				.orElseThrow(() -> new ProductoNoEncontradoException(id));
	}

	public List<Producto> buscarPorNombre(String nombre) {
		return productoRepository.findByNombreContainingIgnoreCase(nombre);
	}

	public Producto agregarProducto(Producto producto) {
		if (producto.getCategoria() != null && producto.getCategoria().getId() != null) {
			Categoria categoria = categoriaRepository.findById(producto.getCategoria().getId())
					.orElseThrow(() -> new CategoriaNoEncontradaException(producto.getCategoria().getId()));
			producto.setCategoria(categoria);
		}
		return productoRepository.save(producto);
	}

	public Producto actualizarProducto(Long id, Producto cambios) {
		Producto actual = buscarPorId(id);
		actual.setNombre(cambios.getNombre());
		actual.setDescripcion(cambios.getDescripcion());
		actual.setPrecio(cambios.getPrecio());
		actual.setImagen(cambios.getImagen());
		actual.setStock(cambios.getStock());
		if (cambios.getCategoria() != null && cambios.getCategoria().getId() != null) {
			Categoria categoria = categoriaRepository.findById(cambios.getCategoria().getId())
					.orElseThrow(() -> new CategoriaNoEncontradaException(cambios.getCategoria().getId()));
			actual.setCategoria(categoria);
		} else {
			actual.setCategoria(null);
		}
		return productoRepository.save(actual);
	}

	public void eliminarProducto(Long id) {
		Producto producto = buscarPorId(id);
		productoRepository.delete(producto);
	}

	public Producto actualizarPrecioYStock(Long id, Double precio, Integer stock) {
		Producto producto = buscarPorId(id);
		if (precio != null) {
			if (!Double.isFinite(precio) || precio <= 0) {
				throw new IllegalArgumentException("El precio debe ser mayor que cero.");
			}
			producto.setPrecio(precio);
		}
		if (stock != null) {
			if (stock < 0) {
				throw new IllegalArgumentException("El stock no puede ser negativo.");
			}
			producto.setStock(stock);
		}
		return productoRepository.save(producto);
	}

	public List<Producto> listarStockBajo(int minimo) {
		return productoRepository.findByStockLessThanEqual(minimo);
	}
}
