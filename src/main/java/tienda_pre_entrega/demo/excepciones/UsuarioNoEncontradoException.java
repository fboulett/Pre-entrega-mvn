package tienda_pre_entrega.demo.excepciones;

public class UsuarioNoEncontradoException extends RuntimeException {
	public UsuarioNoEncontradoException(Long id) {
		super("No existe un usuario con ID " + id + ".");
	}
}
