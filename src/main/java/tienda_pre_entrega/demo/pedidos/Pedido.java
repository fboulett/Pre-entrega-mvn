package tienda_pre_entrega.demo.pedidos;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import tienda_pre_entrega.demo.usuarios.Usuario;

@Entity
@Table(name = "pedidos")
public class Pedido {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "usuario_id", nullable = false)
	@JsonIgnoreProperties("pedidos")
	private Usuario usuario;

	@OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<LineaPedido> lineas = new ArrayList<>();

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private EstadoPedido estado = EstadoPedido.PENDIENTE;

	@Column(nullable = false)
	private double total;

	@Column(nullable = false)
	private Instant fechaCreacion;

	@PrePersist
	void inicializarFecha() {
		if (fechaCreacion == null) {
			fechaCreacion = Instant.now();
		}
	}

	public Long getId() {
		return id;
	}

	public Usuario getUsuario() {
		return usuario;
	}

	public void setUsuario(Usuario usuario) {
		this.usuario = usuario;
	}

	public List<LineaPedido> getLineas() {
		return lineas;
	}

	public void agregarLinea(LineaPedido linea) {
		linea.setPedido(this);
		lineas.add(linea);
	}

	public EstadoPedido getEstado() {
		return estado;
	}

	public void setEstado(EstadoPedido estado) {
		this.estado = estado;
	}

	public double getTotal() {
		return total;
	}

	public void setTotal(double total) {
		this.total = total;
	}

	public Instant getFechaCreacion() {
		return fechaCreacion;
	}

	public double calcularTotal() {
		return lineas.stream().mapToDouble(LineaPedido::calcularSubtotal).sum();
	}
}
