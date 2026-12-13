package cl.gasvolcan.api.selecciones;

import cl.gasvolcan.api.usuarios.Usuario;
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
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "selecciones")
public class SeleccionHistorial {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "usuario_id", nullable = false)
	private Usuario usuario;

	@Enumerated(EnumType.STRING)
	@Column(name = "metodo_pago", nullable = false, length = 20)
	private MetodoPagoSimulado metodoPago;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private EstadoSeleccion estado;

	@Column(name = "direccion_entrega", length = 300)
	private String direccionEntrega;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal total;

	@Column(name = "creado_en", nullable = false)
	private Instant creadoEn;

	@Column(name = "actualizado_en", nullable = false)
	private Instant actualizadoEn;

	@OneToMany(mappedBy = "seleccion", cascade = CascadeType.ALL, orphanRemoval = true)
	private final List<SeleccionHistorialItem> items = new ArrayList<>();

	protected SeleccionHistorial() {
	}

	public SeleccionHistorial(
			Usuario usuario,
			MetodoPagoSimulado metodoPago,
			String direccionEntrega) {
		this.usuario = usuario;
		this.metodoPago = metodoPago;
		this.direccionEntrega = direccionEntrega;
		this.estado = EstadoSeleccion.PENDIENTE;
		this.total = BigDecimal.ZERO;
		this.creadoEn = Instant.now();
		this.actualizadoEn = this.creadoEn;
	}

	public void agregarItem(SeleccionHistorialItem item) {
		items.add(item);
		item.asignarSeleccion(this);
		recalcularTotal();
		actualizarFecha();
	}

	public void reemplazarItems(List<SeleccionHistorialItem> nuevosItems) {
		items.clear();
		for (SeleccionHistorialItem item : nuevosItems) {
			items.add(item);
			item.asignarSeleccion(this);
		}
		recalcularTotal();
		actualizarFecha();
	}

	public void actualizar(MetodoPagoSimulado metodoPago, String direccionEntrega, EstadoSeleccion estado) {
		this.metodoPago = metodoPago;
		this.direccionEntrega = direccionEntrega;
		if (estado != null) {
			this.estado = estado;
		}
		actualizarFecha();
	}

	private void recalcularTotal() {
		total = items.stream()
				.map(SeleccionHistorialItem::getSubtotal)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
	}

	private void actualizarFecha() {
		actualizadoEn = Instant.now();
	}

	public Long getId() {
		return id;
	}

	public Usuario getUsuario() {
		return usuario;
	}

	public MetodoPagoSimulado getMetodoPago() {
		return metodoPago;
	}

	public EstadoSeleccion getEstado() {
		return estado;
	}

	public String getDireccionEntrega() {
		return direccionEntrega;
	}

	public BigDecimal getTotal() {
		return total;
	}

	public Instant getCreadoEn() {
		return creadoEn;
	}

	public Instant getActualizadoEn() {
		return actualizadoEn;
	}

	public List<SeleccionHistorialItem> getItems() {
		return items;
	}
}
