package cl.gasvolcan.api.seleccion;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/seleccion")
@Tag(name = "Mi selección", description = "Productos seleccionados por el cliente.")
@SecurityRequirement(name = "bearerAuth")
public class SeleccionController {

	private final SeleccionService seleccionService;

	public SeleccionController(SeleccionService seleccionService) {
		this.seleccionService = seleccionService;
	}

	@GetMapping
	@Operation(summary = "Consultar mi selección")
	@ApiResponse(responseCode = "200", description = "Productos de la selección.")
	public List<SeleccionResponse> listar(@AuthenticationPrincipal Jwt jwt) {
		return seleccionService.listar(jwt.getSubject());
	}

	@PostMapping
	@ResponseStatus(HttpStatus.OK)
	@Operation(summary = "Agregar un producto a mi selección")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Producto agregado a la selección."),
			@ApiResponse(responseCode = "400", description = "Cantidad o stock no válidos."),
			@ApiResponse(responseCode = "404", description = "No existe la cuenta o el producto.")
	})
	public SeleccionResponse agregar(
			@AuthenticationPrincipal Jwt jwt,
			@Valid @RequestBody SeleccionRequest solicitud) {
		return seleccionService.agregar(jwt.getSubject(), solicitud);
	}

	@DeleteMapping("/{codigoProducto}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@Operation(summary = "Quitar un producto de mi selección")
	@ApiResponses({
			@ApiResponse(responseCode = "204", description = "Producto quitado."),
			@ApiResponse(responseCode = "404", description = "El producto no está seleccionado.")
	})
	public void eliminar(
			@AuthenticationPrincipal Jwt jwt,
			@PathVariable String codigoProducto) {
		seleccionService.eliminar(jwt.getSubject(), codigoProducto);
	}

	@DeleteMapping
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@Operation(summary = "Vaciar mi selección")
	public void vaciar(@AuthenticationPrincipal Jwt jwt) {
		seleccionService.vaciar(jwt.getSubject());
	}
}
