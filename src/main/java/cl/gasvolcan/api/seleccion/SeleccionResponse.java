package cl.gasvolcan.api.seleccion;

import cl.gasvolcan.api.productos.Producto;

import java.math.BigDecimal;

public record SeleccionResponse(
		String codigoProducto,
		String nombreProducto,
		String categoria,
		String unidad,
		int cantidad,
		BigDecimal precioResidencial,
		BigDecimal precioComercial) {

	public static SeleccionResponse desde(SeleccionItem item) {
		Producto producto = item.getProducto();
		return new SeleccionResponse(
				producto.getCodigo(),
				producto.getNombre(),
				producto.getCategoria(),
				producto.getUnidad(),
				item.getCantidad(),
				producto.getPrecioResidencial(),
				producto.getPrecioComercial());
	}
}
