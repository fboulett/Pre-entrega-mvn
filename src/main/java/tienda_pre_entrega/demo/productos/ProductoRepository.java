package tienda_pre_entrega.demo.productos;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
	List<Producto> findByNombreContainingIgnoreCase(String nombre);
	List<Producto> findByStockLessThanEqual(int stock);
	java.util.Optional<Producto> findByNombreIgnoreCase(String nombre);
}
