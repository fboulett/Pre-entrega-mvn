package tienda_pre_entrega.demo.productos;

public class Producto {

	private static int contadorIds;

	private final int id;
	private String nombre;
	private double precio;
	private int stock;

	public Producto(String nombre, double precio, int stock) {
		this.id = ++contadorIds;
		setNombre(nombre);
		setPrecio(precio);
		setStock(stock);
	}

	public int getId() {
		return id;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		if (nombre == null || nombre.isBlank()) {
			throw new IllegalArgumentException("El nombre no puede estar vacío.");
		}
		this.nombre = nombre.trim();
	}

	public double getPrecio() {
		return precio;
	}

	public void setPrecio(double precio) {
		if (!Double.isFinite(precio) || precio < 0) {
			throw new IllegalArgumentException("El precio debe ser un número finito no negativo.");
		}
		this.precio = precio;
	}

	public int getStock() {
		return stock;
	}

	public void setStock(int stock) {
		if (stock < 0) {
			throw new IllegalArgumentException("El stock no puede ser negativo.");
		}
		this.stock = stock;
	}

	public void mostrarInfo() {
		System.out.printf("ID: %d | Nombre: %s | Precio: %.2f | Stock: %d%n",
				id, nombre, precio, stock);
	}
}
