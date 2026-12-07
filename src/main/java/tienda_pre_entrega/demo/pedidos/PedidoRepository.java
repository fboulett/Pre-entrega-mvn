package tienda_pre_entrega.demo.pedidos;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
	List<Pedido> findByUsuarioIdOrderByFechaCreacionDesc(Long usuarioId);
}
