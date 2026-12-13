package cl.gasvolcan.api.selecciones;

import java.math.BigDecimal;

public record ItemSeleccionResponse(
		String codigoProducto,
		String nombreProducto,
		int cantidad,
		BigDecimal precioUnitario,
		BigDecimal subtotal) {

	public static ItemSeleccionResponse desde(SeleccionHistorialItem item) {
		return new ItemSeleccionResponse(
				item.getCodigoProducto(),
				item.getNombreProducto(),
				item.getCantidad(),
				item.getPrecioUnitario(),
				item.getSubtotal());
	}
}
