package cl.gasvolcan.api.selecciones;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/selecciones")
@Tag(name = "Historial de selecciones", description = "Comprobantes ficticios independientes del carrito.")
@SecurityRequirement(name = "bearerAuth")
public class SeleccionHistorialController {

	private final SeleccionHistorialService seleccionService;

	public SeleccionHistorialController(SeleccionHistorialService seleccionService) {
		this.seleccionService = seleccionService;
	}

	@GetMapping
	@Operation(summary = "Consultar selecciones propias o todas si eres administrador")
	public List<SeleccionHistorialResponse> listar(@AuthenticationPrincipal Jwt jwt) {
		return seleccionService.listar(jwt.getSubject(), esAdministrador(jwt));
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	@Operation(summary = "Crear una selección en el historial")
	public SeleccionHistorialResponse crear(
			@AuthenticationPrincipal Jwt jwt,
			@Valid @RequestBody SeleccionHistorialRequest solicitud) {
		return seleccionService.crear(jwt.getSubject(), solicitud);
	}

	@GetMapping("/{id}")
	@Operation(summary = "Consultar una selección por identificador")
	public SeleccionHistorialResponse obtener(
			@AuthenticationPrincipal Jwt jwt,
			@PathVariable Long id) {
		return seleccionService.obtener(id, jwt.getSubject(), esAdministrador(jwt));
	}

	@PutMapping("/{id}")
	@Operation(summary = "Actualizar una selección del historial")
	public SeleccionHistorialResponse actualizar(
			@AuthenticationPrincipal Jwt jwt,
			@PathVariable Long id,
			@Valid @RequestBody SeleccionHistorialUpdateRequest solicitud) {
		return seleccionService.actualizar(
				id,
				jwt.getSubject(),
				esAdministrador(jwt),
				solicitud);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@Operation(summary = "Eliminar una selección del historial")
	public void eliminar(
			@AuthenticationPrincipal Jwt jwt,
			@PathVariable Long id) {
		seleccionService.eliminar(id, jwt.getSubject(), esAdministrador(jwt));
	}

	private boolean esAdministrador(Jwt jwt) {
		List<String> roles = jwt.getClaimAsStringList("roles");
		return roles != null && roles.contains("ADMINISTRADOR");
	}
}
