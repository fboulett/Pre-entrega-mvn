package tienda_pre_entrega.demo.pedidos;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {
	private final PedidoService pedidoService;

	public PedidoController(PedidoService pedidoService) {
		this.pedidoService = pedidoService;
	}

	@GetMapping
	public List<Pedido> listar(@RequestParam(required = false) Long usuarioId) {
		if (usuarioId != null) {
			return pedidoService.listarPorUsuario(usuarioId);
		}
		return pedidoService.listarPedidos();
	}

	@GetMapping("/{id}")
	public Pedido buscarPorId(@PathVariable Long id) {
		return pedidoService.buscarPorId(id);
	}

	@PostMapping
	public ResponseEntity<Pedido> crear(@Valid @RequestBody PedidoRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(pedidoService.crearPedido(request));
	}

	@PatchMapping("/{id}/estado")
	public Pedido cambiarEstado(@PathVariable Long id, @RequestParam EstadoPedido estado) {
		return pedidoService.cambiarEstado(id, estado);
	}
}
