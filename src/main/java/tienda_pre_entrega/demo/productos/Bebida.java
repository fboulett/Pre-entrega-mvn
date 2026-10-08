package tienda_pre_entrega.demo.productos;

public class Bebida extends Producto {

	private double volumenLitros;

	public Bebida(String nombre, double precio, int stock, double volumenLitros) {
		super(nombre, precio, stock);
		setVolumenLitros(volumenLitros);
	}

	public double getVolumenLitros() {
		return volumenLitros;
	}

	public void setVolumenLitros(double volumenLitros) {
		if (!Double.isFinite(volumenLitros) || volumenLitros < 0) {
			throw new IllegalArgumentException("El volumen debe ser un número finito no negativo.");
		}
		this.volumenLitros = volumenLitros;
	}

	@Override
	public void mostrarInfo() {
		System.out.printf("ID: %d | Bebida: %s | Precio: %.2f | Stock: %d | Volumen: %.2f L%n",
				getId(), getNombre(), getPrecio(), getStock(), volumenLitros);
	}
}
