package tienda_pre_entrega.demo.categorias;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tienda_pre_entrega.demo.excepciones.CategoriaNoEncontradaException;

@Service
@Transactional
public class CategoriaService {
	private final CategoriaRepository categoriaRepository;

	public CategoriaService(CategoriaRepository categoriaRepository) {
		this.categoriaRepository = categoriaRepository;
	}

	public List<Categoria> listar() {
		return categoriaRepository.findAll();
	}

	public Categoria buscarPorId(Long id) {
		return categoriaRepository.findById(id)
				.orElseThrow(() -> new CategoriaNoEncontradaException(id));
	}

	public Categoria crear(Categoria categoria) {
		return categoriaRepository.save(categoria);
	}

	public Categoria actualizar(Long id, Categoria cambios) {
		Categoria actual = buscarPorId(id);
		actual.setNombre(cambios.getNombre());
		actual.setDescripcion(cambios.getDescripcion());
		return categoriaRepository.save(actual);
	}

	public void eliminar(Long id) {
		Categoria categoria = buscarPorId(id);
		categoriaRepository.delete(categoria);
	}
}
