package cl.gasvolcan.api.seleccion;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record SeleccionRequest(
		@NotBlank String codigoProducto,
		@Positive int cantidad) {
}
