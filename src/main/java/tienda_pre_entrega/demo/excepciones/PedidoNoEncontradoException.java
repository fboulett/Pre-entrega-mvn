package tienda_pre_entrega.demo.excepciones;

public class PedidoNoEncontradoException extends RuntimeException {
	public PedidoNoEncontradoException(Long id) {
		super("No existe un pedido con ID " + id + ".");
	}
}
