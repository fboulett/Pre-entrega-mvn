package tienda_pre_entrega.demo.excepciones;

import java.time.Instant;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
	@ExceptionHandler(ProductoNoEncontradoException.class)
	public ResponseEntity<ApiError> productoNoEncontrado(ProductoNoEncontradoException exception) {
		return respuesta(HttpStatus.NOT_FOUND, exception.getMessage(), Map.of());
	}

	@ExceptionHandler(CategoriaNoEncontradaException.class)
	public ResponseEntity<ApiError> categoriaNoEncontrada(CategoriaNoEncontradaException exception) {
		return respuesta(HttpStatus.NOT_FOUND, exception.getMessage(), Map.of());
	}

	@ExceptionHandler(StockInsuficienteException.class)
	public ResponseEntity<ApiError> stockInsuficiente(StockInsuficienteException exception) {
		return respuesta(HttpStatus.BAD_REQUEST, exception.getMessage(), Map.of());
	}

	@ExceptionHandler(UsuarioNoEncontradoException.class)
	public ResponseEntity<ApiError> usuarioNoEncontrado(UsuarioNoEncontradoException exception) {
		return respuesta(HttpStatus.NOT_FOUND, exception.getMessage(), Map.of());
	}

	@ExceptionHandler(PedidoNoEncontradoException.class)
	public ResponseEntity<ApiError> pedidoNoEncontrado(PedidoNoEncontradoException exception) {
		return respuesta(HttpStatus.NOT_FOUND, exception.getMessage(), Map.of());
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<ApiError> argumentoInvalido(IllegalArgumentException exception) {
		return respuesta(HttpStatus.BAD_REQUEST, exception.getMessage(), Map.of());
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiError> validacion(MethodArgumentNotValidException exception) {
		Map<String, String> campos = exception.getBindingResult().getFieldErrors().stream()
				.collect(Collectors.toMap(error -> error.getField(), error -> error.getDefaultMessage(),
						(primero, segundo) -> primero));
		return respuesta(HttpStatus.BAD_REQUEST, "Los datos enviados no son válidos.", campos);
	}

	private ResponseEntity<ApiError> respuesta(HttpStatus status, String message, Map<String, String> fields) {
		ApiError error = new ApiError(Instant.now(), status.value(), status.getReasonPhrase(), message, fields);
		return ResponseEntity.status(status).body(error);
	}
}
