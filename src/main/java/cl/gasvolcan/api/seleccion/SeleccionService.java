package cl.gasvolcan.api.seleccion;

import cl.gasvolcan.api.comun.RecursoNoEncontradoException;
import cl.gasvolcan.api.productos.Producto;
import cl.gasvolcan.api.productos.ProductoRepository;
import cl.gasvolcan.api.usuarios.Usuario;
import cl.gasvolcan.api.usuarios.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class SeleccionService {

	private final SeleccionRepository seleccionRepository;
	private final UsuarioRepository usuarioRepository;
	private final ProductoRepository productoRepository;

	public SeleccionService(
			SeleccionRepository seleccionRepository,
			UsuarioRepository usuarioRepository,
			ProductoRepository productoRepository) {
		this.seleccionRepository = seleccionRepository;
		this.usuarioRepository = usuarioRepository;
		this.productoRepository = productoRepository;
	}

	@Transactional(readOnly = true)
	public List<SeleccionResponse> listar(String emailUsuario) {
		Usuario usuario = buscarUsuario(emailUsuario);
		return seleccionRepository.findAllByUsuarioOrderByIdAsc(usuario).stream()
				.map(SeleccionResponse::desde)
				.toList();
	}

	public SeleccionResponse agregar(String emailUsuario, SeleccionRequest solicitud) {
		Usuario usuario = buscarUsuario(emailUsuario);
		Producto producto = productoRepository.findById(solicitud.codigoProducto())
				.orElseThrow(() -> new RecursoNoEncontradoException(
						"No se encontró el producto " + solicitud.codigoProducto() + "."));

		SeleccionItem item = seleccionRepository.findByUsuarioAndProducto(usuario, producto)
				.orElseGet(() -> new SeleccionItem(usuario, producto, 0));
		int cantidadTotal;
		try {
			cantidadTotal = Math.addExact(item.getCantidad(), solicitud.cantidad());
		} catch (ArithmeticException excepcion) {
			throw new DatosSeleccionInvalidosException(
					"La cantidad solicitada supera el límite permitido.");
		}
		if (cantidadTotal > producto.getStock()) {
			throw new DatosSeleccionInvalidosException(
					"La cantidad seleccionada supera el stock disponible.");
		}

		item.agregarCantidad(solicitud.cantidad());
		return SeleccionResponse.desde(seleccionRepository.save(item));
	}

	public void eliminar(String emailUsuario, String codigoProducto) {
		Usuario usuario = buscarUsuario(emailUsuario);
		seleccionRepository.findByUsuarioAndProducto_Codigo(usuario, codigoProducto)
				.orElseThrow(() -> new RecursoNoEncontradoException(
						"El producto no está en la selección."));
		seleccionRepository.deleteByUsuarioAndProducto_Codigo(usuario, codigoProducto);
	}

	public void vaciar(String emailUsuario) {
		seleccionRepository.deleteAllByUsuario(buscarUsuario(emailUsuario));
	}

	private Usuario buscarUsuario(String email) {
		return usuarioRepository.findByEmailIgnoreCase(email)
				.orElseThrow(() -> new RecursoNoEncontradoException(
						"No se encontró la cuenta asociada al token."));
	}
}
