package tienda_pre_entrega.demo.excepciones;

public class ProductoNoEncontradoException extends RuntimeException {
	public ProductoNoEncontradoException(Long id) {
		super("No existe un producto con ID " + id + ".");
	}
}
