package cl.gasvolcan.api.seleccion;

import cl.gasvolcan.api.productos.Producto;
import cl.gasvolcan.api.usuarios.Usuario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
		name = "seleccion_items",
		uniqueConstraints = @UniqueConstraint(
				name = "uk_seleccion_usuario_producto",
				columnNames = {"usuario_id", "producto_codigo"}))
public class SeleccionItem {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "usuario_id", nullable = false)
	private Usuario usuario;

	@ManyToOne(fetch = FetchType.EAGER, optional = false)
	@JoinColumn(name = "producto_codigo", nullable = false)
	private Producto producto;

	@Column(nullable = false)
	private Integer cantidad;

	protected SeleccionItem() {
	}

	public SeleccionItem(Usuario usuario, Producto producto, int cantidad) {
		this.usuario = usuario;
		this.producto = producto;
		this.cantidad = cantidad;
	}

	public void agregarCantidad(int cantidad) {
		this.cantidad += cantidad;
	}

	public Producto getProducto() {
		return producto;
	}

	public Integer getCantidad() {
		return cantidad;
	}
}
