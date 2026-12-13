package cl.gasvolcan.api.selecciones;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "seleccion_items_historial")
public class SeleccionHistorialItem {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "seleccion_id", nullable = false)
	private SeleccionHistorial seleccion;

	@Column(name = "producto_codigo", nullable = false, length = 35)
	private String codigoProducto;

	@Column(nullable = false, length = 120)
	private String nombreProducto;

	@Column(nullable = false)
	private Integer cantidad;

	@Column(name = "precio_unitario", nullable = false, precision = 12, scale = 2)
	private BigDecimal precioUnitario;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal subtotal;

	protected SeleccionHistorialItem() {
	}

	public SeleccionHistorialItem(
			String codigoProducto,
			String nombreProducto,
			int cantidad,
			BigDecimal precioUnitario) {
		this.codigoProducto = codigoProducto;
		this.nombreProducto = nombreProducto;
		this.cantidad = cantidad;
		this.precioUnitario = precioUnitario;
		this.subtotal = precioUnitario.multiply(BigDecimal.valueOf(cantidad));
	}

	void asignarSeleccion(SeleccionHistorial seleccion) {
		this.seleccion = seleccion;
	}

	public String getCodigoProducto() {
		return codigoProducto;
	}

	public String getNombreProducto() {
		return nombreProducto;
	}

	public Integer getCantidad() {
		return cantidad;
	}

	public BigDecimal getPrecioUnitario() {
		return precioUnitario;
	}

	public BigDecimal getSubtotal() {
		return subtotal;
	}
}
