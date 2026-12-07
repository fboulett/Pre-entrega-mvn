package tienda_pre_entrega.demo.excepciones;

public class CategoriaNoEncontradaException extends RuntimeException {
	public CategoriaNoEncontradaException(Long id) {
		super("No existe una categoría con ID " + id + ".");
	}
}
