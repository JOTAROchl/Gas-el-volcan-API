package cl.gasvolcan.api.selecciones;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record SeleccionHistorialResponse(
		Long id,
		String emailUsuario,
		MetodoPagoSimulado metodoPago,
		EstadoSeleccion estado,
		String direccionEntrega,
		BigDecimal total,
		Instant creadoEn,
		Instant actualizadoEn,
		List<ItemSeleccionResponse> items) {

	public static SeleccionHistorialResponse desde(SeleccionHistorial seleccion) {
		List<ItemSeleccionResponse> items = seleccion.getItems().stream()
				.map(ItemSeleccionResponse::desde)
				.toList();
		return new SeleccionHistorialResponse(
				seleccion.getId(),
				seleccion.getUsuario().getEmail(),
				seleccion.getMetodoPago(),
				seleccion.getEstado(),
				seleccion.getDireccionEntrega(),
				seleccion.getTotal(),
				seleccion.getCreadoEn(),
				seleccion.getActualizadoEn(),
				items);
	}
}
