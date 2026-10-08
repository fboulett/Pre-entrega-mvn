package tienda_pre_entrega.demo.productos;

public class Comida extends Producto {

	private String fechaVencimiento;

	public Comida(String nombre, double precio, int stock, String fechaVencimiento) {
		super(nombre, precio, stock);
		setFechaVencimiento(fechaVencimiento);
	}

	public String getFechaVencimiento() {
		return fechaVencimiento;
	}

	public void setFechaVencimiento(String fechaVencimiento) {
		if (fechaVencimiento == null || fechaVencimiento.isBlank()) {
			throw new IllegalArgumentException("La fecha de vencimiento no puede estar vacía.");
		}
		this.fechaVencimiento = fechaVencimiento.trim();
	}

	@Override
	public void mostrarInfo() {
		System.out.printf("ID: %d | Comida: %s | Precio: %.2f | Stock: %d | Vence: %s%n",
				getId(), getNombre(), getPrecio(), getStock(), fechaVencimiento);
	}
}
