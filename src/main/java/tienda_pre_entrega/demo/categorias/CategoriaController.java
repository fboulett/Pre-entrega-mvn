package tienda_pre_entrega.demo.categorias;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {
	private final CategoriaService categoriaService;

	public CategoriaController(CategoriaService categoriaService) {
		this.categoriaService = categoriaService;
	}

	@GetMapping
	public List<Categoria> listar() {
		return categoriaService.listar();
	}

	@GetMapping("/{id}")
	public Categoria buscarPorId(@PathVariable Long id) {
		return categoriaService.buscarPorId(id);
	}

	@PostMapping
	public ResponseEntity<Categoria> crear(@Valid @RequestBody Categoria categoria) {
		return ResponseEntity.status(HttpStatus.CREATED).body(categoriaService.crear(categoria));
	}

	@PutMapping("/{id}")
	public Categoria actualizar(@PathVariable Long id, @Valid @RequestBody Categoria categoria) {
		return categoriaService.actualizar(id, categoria);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@PathVariable Long id) {
		categoriaService.eliminar(id);
		return ResponseEntity.noContent().build();
	}
}
