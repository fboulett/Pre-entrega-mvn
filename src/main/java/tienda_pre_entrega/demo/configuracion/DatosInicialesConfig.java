package tienda_pre_entrega.demo.configuracion;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import tienda_pre_entrega.demo.categorias.Categoria;
import tienda_pre_entrega.demo.categorias.CategoriaRepository;
import tienda_pre_entrega.demo.pedidos.EstadoPedido;
import tienda_pre_entrega.demo.pedidos.LineaPedido;
import tienda_pre_entrega.demo.pedidos.Pedido;
import tienda_pre_entrega.demo.pedidos.PedidoRepository;
import tienda_pre_entrega.demo.productos.Producto;
import tienda_pre_entrega.demo.productos.ProductoRepository;
import tienda_pre_entrega.demo.usuarios.Usuario;
import tienda_pre_entrega.demo.usuarios.UsuarioRepository;

@Component
@Profile("!test")
public class DatosInicialesConfig implements CommandLineRunner {
	private final CategoriaRepository categoriaRepository;
	private final ProductoRepository productoRepository;
	private final UsuarioRepository usuarioRepository;
	private final PedidoRepository pedidoRepository;

	public DatosInicialesConfig(CategoriaRepository categoriaRepository,
			ProductoRepository productoRepository,
			UsuarioRepository usuarioRepository,
			PedidoRepository pedidoRepository) {
		this.categoriaRepository = categoriaRepository;
		this.productoRepository = productoRepository;
		this.usuarioRepository = usuarioRepository;
		this.pedidoRepository = pedidoRepository;
	}

	@Override
	public void run(String... args) {
		Categoria tecnologia = crearCategoria("Tecnologia",
				"Computadoras, accesorios y dispositivos tecnologicos");
		Categoria perifericos = crearCategoria("Perifericos",
				"Teclados, mouse, auriculares y accesorios");

		Producto notebook = crearProducto("Notebook Apex 15",
				"Notebook liviana para estudio y trabajo", 899999.0,
				tecnologia, "https://images.unsplash.com/photo-1496181133206-80ce9b88a853",
				12);
		Producto teclado = crearProducto("Teclado Mecanico Apex",
				"Teclado mecanico con iluminacion RGB", 68999.0,
				perifericos, "https://images.unsplash.com/photo-1587829741301-dc798b83add3",
				3);
		Producto mouse = crearProducto("Mouse Gamer Apex",
				"Mouse ergonomico con sensor de alta precision", 24999.0,
				perifericos, "https://images.unsplash.com/photo-1527814050087-3793815479db",
				18);

		Usuario usuario = usuarioRepository.findByEmailIgnoreCase("demo@tiendaapex.com")
				.orElseGet(() -> {
					Usuario nuevo = new Usuario();
					nuevo.setNombre("Usuario de prueba");
					nuevo.setEmail("demo@tiendaapex.com");
					return usuarioRepository.save(nuevo);
				});

		if (pedidoRepository.count() == 0) {
			Pedido pedido = new Pedido();
			pedido.setUsuario(usuario);
			pedido.setEstado(EstadoPedido.PENDIENTE);
			pedido.agregarLinea(new LineaPedido(teclado, 1));
			pedido.agregarLinea(new LineaPedido(mouse, 2));
			pedido.setTotal(pedido.calcularTotal());
			pedidoRepository.save(pedido);
		}
	}

	private Categoria crearCategoria(String nombre, String descripcion) {
		return categoriaRepository.findByNombreIgnoreCase(nombre)
				.orElseGet(() -> {
					Categoria categoria = new Categoria();
					categoria.setNombre(nombre);
					categoria.setDescripcion(descripcion);
					return categoriaRepository.save(categoria);
				});
	}

	private Producto crearProducto(String nombre, String descripcion, double precio,
			Categoria categoria, String imagen, int stock) {
		return productoRepository.findByNombreIgnoreCase(nombre)
				.orElseGet(() -> {
					Producto producto = new Producto();
					producto.setNombre(nombre);
					producto.setDescripcion(descripcion);
					producto.setPrecio(precio);
					producto.setCategoria(categoria);
					producto.setImagen(imagen);
					producto.setStock(stock);
					return productoRepository.save(producto);
				});
	}
}
