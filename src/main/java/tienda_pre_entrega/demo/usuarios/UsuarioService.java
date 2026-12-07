package tienda_pre_entrega.demo.usuarios;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tienda_pre_entrega.demo.excepciones.UsuarioNoEncontradoException;

@Service
@Transactional
public class UsuarioService {
	private final UsuarioRepository usuarioRepository;

	public UsuarioService(UsuarioRepository usuarioRepository) {
		this.usuarioRepository = usuarioRepository;
	}

	public List<Usuario> listar() {
		return usuarioRepository.findAll();
	}

	public Usuario buscarPorId(Long id) {
		return usuarioRepository.findById(id)
				.orElseThrow(() -> new UsuarioNoEncontradoException(id));
	}

	public Usuario crear(Usuario usuario) {
		return usuarioRepository.save(usuario);
	}

	public void eliminar(Long id) {
		usuarioRepository.delete(buscarPorId(id));
	}
}
