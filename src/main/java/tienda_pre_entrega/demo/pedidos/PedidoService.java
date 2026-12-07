package tienda_pre_entrega.demo.pedidos;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tienda_pre_entrega.demo.excepciones.PedidoNoEncontradoException;
import tienda_pre_entrega.demo.excepciones.StockInsuficienteException;
import tienda_pre_entrega.demo.productos.Producto;
import tienda_pre_entrega.demo.productos.ProductoService;
import tienda_pre_entrega.demo.usuarios.Usuario;
import tienda_pre_entrega.demo.usuarios.UsuarioService;

@Service
@Transactional
public class PedidoService {
	private final PedidoRepository pedidoRepository;
	private final UsuarioService usuarioService;
	private final ProductoService productoService;

	public PedidoService(PedidoRepository pedidoRepository, UsuarioService usuarioService,
			ProductoService productoService) {
		this.pedidoRepository = pedidoRepository;
		this.usuarioService = usuarioService;
		this.productoService = productoService;
	}

	public List<Pedido> listarPedidos() {
		return pedidoRepository.findAll();
	}

	public Pedido buscarPorId(Long id) {
		return pedidoRepository.findById(id)
				.orElseThrow(() -> new PedidoNoEncontradoException(id));
	}

	public List<Pedido> listarPorUsuario(Long usuarioId) {
		usuarioService.buscarPorId(usuarioId);
		return pedidoRepository.findByUsuarioIdOrderByFechaCreacionDesc(usuarioId);
	}

	public Pedido crearPedido(PedidoRequest request) {
		Usuario usuario = usuarioService.buscarPorId(request.usuarioId());
		Pedido pedido = new Pedido();
		pedido.setUsuario(usuario);

		Map<Long, Integer> cantidades = new HashMap<>();
		for (PedidoRequest.LineaRequest lineaRequest : request.lineas()) {
			cantidades.merge(lineaRequest.productoId(), lineaRequest.cantidad(), Integer::sum);
		}

		for (Map.Entry<Long, Integer> entrada : cantidades.entrySet()) {
			Producto producto = productoService.buscarPorId(entrada.getKey());
			int cantidad = entrada.getValue();
			if (cantidad > producto.getStock()) {
				throw new StockInsuficienteException(producto, producto.getStock(), cantidad);
			}
			pedido.agregarLinea(new LineaPedido(producto, cantidad));
		}

		pedido.setTotal(pedido.calcularTotal());
		return pedidoRepository.save(pedido);
	}

	public Pedido cambiarEstado(Long id, EstadoPedido estado) {
		Pedido pedido = buscarPorId(id);
		if (pedido.getEstado() == EstadoPedido.CANCELADO
				|| pedido.getEstado() == EstadoPedido.ENTREGADO) {
			throw new IllegalArgumentException("No se puede cambiar el estado de un pedido cerrado.");
		}
		if (estado == EstadoPedido.CONFIRMADO
				&& pedido.getEstado() != EstadoPedido.CONFIRMADO) {
			descontarStock(pedido);
		}
		pedido.setEstado(estado);
		pedido.setTotal(pedido.calcularTotal());
		return pedidoRepository.save(pedido);
	}

	private void descontarStock(Pedido pedido) {
		for (LineaPedido linea : pedido.getLineas()) {
			Producto producto = linea.getProducto();
			int nuevoStock = producto.getStock() - linea.getCantidad();
			if (nuevoStock < 0) {
				throw new StockInsuficienteException(producto, producto.getStock(), linea.getCantidad());
			}
			producto.setStock(nuevoStock);
		}
	}
}
