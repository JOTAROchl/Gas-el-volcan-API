package cl.gasvolcan.api.selecciones;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record ItemSeleccionRequest(
		@NotBlank String codigoProducto,
		@Positive int cantidad) {
}
