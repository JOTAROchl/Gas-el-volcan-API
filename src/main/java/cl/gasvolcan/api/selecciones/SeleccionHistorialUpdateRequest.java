package cl.gasvolcan.api.selecciones;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record SeleccionHistorialUpdateRequest(
		@NotNull MetodoPagoSimulado metodoPago,
		@Size(max = 300) String direccionEntrega,
		EstadoSeleccion estado,
		@NotEmpty @Valid List<ItemSeleccionRequest> items) {
}
