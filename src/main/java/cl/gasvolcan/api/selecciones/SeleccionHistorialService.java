package cl.gasvolcan.api.selecciones;

import cl.gasvolcan.api.comun.RecursoNoEncontradoException;
import cl.gasvolcan.api.productos.Producto;
import cl.gasvolcan.api.productos.ProductoRepository;
import cl.gasvolcan.api.usuarios.Usuario;
import cl.gasvolcan.api.usuarios.UsuarioRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class SeleccionHistorialService {

	private final SeleccionHistorialRepository seleccionRepository;
	private final UsuarioRepository usuarioRepository;
	private final ProductoRepository productoRepository;

	public SeleccionHistorialService(
			SeleccionHistorialRepository seleccionRepository,
			UsuarioRepository usuarioRepository,
			ProductoRepository productoRepository) {
		this.seleccionRepository = seleccionRepository;
		this.usuarioRepository = usuarioRepository;
		this.productoRepository = productoRepository;
	}

	@Transactional(readOnly = true)
	public List<SeleccionHistorialResponse> listar(String email, boolean administrador) {
		if (administrador) {
			return seleccionRepository.findAllByOrderByCreadoEnDesc().stream()
					.map(SeleccionHistorialResponse::desde)
					.toList();
		}
		Usuario usuario = buscarUsuario(email);
		return seleccionRepository.findAllByUsuarioOrderByCreadoEnDesc(usuario).stream()
				.map(SeleccionHistorialResponse::desde)
				.toList();
	}

	public SeleccionHistorialResponse crear(String email, SeleccionHistorialRequest solicitud) {
		Usuario usuario = buscarUsuario(email);
		SeleccionHistorial seleccion = new SeleccionHistorial(
				usuario,
				solicitud.metodoPago(),
				direccionEntrega(solicitud.direccionEntrega(), usuario));

		for (SeleccionHistorialItem item : convertirItems(solicitud.items())) {
			seleccion.agregarItem(item);
		}
		return SeleccionHistorialResponse.desde(seleccionRepository.save(seleccion));
	}

	@Transactional(readOnly = true)
	public SeleccionHistorialResponse obtener(Long id, String email, boolean administrador) {
		SeleccionHistorial seleccion = buscarSeleccion(id);
		validarPropietarioOAdministrador(seleccion, email, administrador);
		return SeleccionHistorialResponse.desde(seleccion);
	}

	public SeleccionHistorialResponse actualizar(
			Long id,
			String email,
			boolean administrador,
			SeleccionHistorialUpdateRequest solicitud) {
		SeleccionHistorial seleccion = buscarSeleccion(id);
		validarPropietarioOAdministrador(seleccion, email, administrador);

		EstadoSeleccion estado = solicitud.estado();
		if (!administrador) {
			if (estado != null && estado != EstadoSeleccion.CANCELADA) {
				throw new AccessDeniedException(
						"Los clientes solo pueden cancelar sus selecciones.");
			}
		}

		List<SeleccionHistorialItem> items = convertirItems(solicitud.items());
		seleccion.reemplazarItems(items);
		seleccion.actualizar(
				solicitud.metodoPago(),
				direccionEntrega(solicitud.direccionEntrega(), seleccion.getUsuario()),
				estado);
		return SeleccionHistorialResponse.desde(seleccionRepository.save(seleccion));
	}

	public void eliminar(Long id, String email, boolean administrador) {
		SeleccionHistorial seleccion = buscarSeleccion(id);
		validarPropietarioOAdministrador(seleccion, email, administrador);
		seleccionRepository.delete(seleccion);
	}

	private List<SeleccionHistorialItem> convertirItems(List<ItemSeleccionRequest> solicitudes) {
		Set<String> codigos = new HashSet<>();
		java.util.ArrayList<SeleccionHistorialItem> items = new java.util.ArrayList<>();
		for (ItemSeleccionRequest solicitud : solicitudes) {
			if (!codigos.add(solicitud.codigoProducto())) {
				throw new DatosSeleccionHistorialInvalidosException(
						"Un producto no puede aparecer repetido en la selección.");
			}
			Producto producto = productoRepository.findById(solicitud.codigoProducto())
					.orElseThrow(() -> new RecursoNoEncontradoException(
							"No se encontró el producto " + solicitud.codigoProducto() + "."));
			if (solicitud.cantidad() > producto.getStock()) {
				throw new DatosSeleccionHistorialInvalidosException(
						"La cantidad seleccionada supera el stock disponible.");
			}
			items.add(new SeleccionHistorialItem(
					producto.getCodigo(),
					producto.getNombre(),
					solicitud.cantidad(),
					producto.getPrecioResidencial()));
		}
		return items;
	}

	private String direccionEntrega(String direccion, Usuario usuario) {
		if (direccion != null && !direccion.isBlank()) {
			return direccion.trim();
		}
		return usuario.getDireccion();
	}

	private SeleccionHistorial buscarSeleccion(Long id) {
		return seleccionRepository.findById(id)
				.orElseThrow(() -> new RecursoNoEncontradoException(
						"No se encontró la selección " + id + "."));
	}

	private Usuario buscarUsuario(String email) {
		return usuarioRepository.findByEmailIgnoreCase(email)
				.orElseThrow(() -> new RecursoNoEncontradoException(
						"No se encontró la cuenta asociada al token."));
	}

	private void validarPropietarioOAdministrador(
			SeleccionHistorial seleccion,
			String email,
			boolean administrador) {
		if (!administrador && !seleccion.getUsuario().getEmail().equalsIgnoreCase(email)) {
			throw new AccessDeniedException(
					"No tienes permiso para acceder a esta selección.");
		}
	}
}
