package tienda_pre_entrega.demo.pedidos;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PedidoRequest(
		@NotNull Long usuarioId,
		@NotEmpty List<@Valid LineaRequest> lineas) {
	public record LineaRequest(@NotNull Long productoId, @Positive int cantidad) {
	}
}
