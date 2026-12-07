package tienda_pre_entrega.demo.usuarios;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
	java.util.Optional<Usuario> findByEmailIgnoreCase(String email);
}
