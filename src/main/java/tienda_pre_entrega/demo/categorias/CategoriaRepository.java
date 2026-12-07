package tienda_pre_entrega.demo.categorias;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
	java.util.Optional<Categoria> findByNombreIgnoreCase(String nombre);
}
