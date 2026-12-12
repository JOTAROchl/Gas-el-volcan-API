package cl.gasvolcan.api.contactos;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/contactos")
@Tag(name = "Contacto", description = "Recepción y administración de consultas.")
public class ContactoController {

	private final ContactoService contactoService;

	public ContactoController(ContactoService contactoService) {
		this.contactoService = contactoService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	@Operation(summary = "Enviar un mensaje de contacto")
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "Mensaje recibido."),
			@ApiResponse(responseCode = "400", description = "Los datos enviados no son válidos.")
	})
	public ContactoResponse crear(@Valid @RequestBody ContactoRequest solicitud) {
		return contactoService.crear(solicitud);
	}

	@GetMapping
	@Operation(summary = "Listar mensajes de contacto")
	@SecurityRequirement(name = "bearerAuth")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Mensajes recibidos."),
			@ApiResponse(responseCode = "401", description = "Se requiere autenticación."),
			@ApiResponse(responseCode = "403", description = "Se requiere rol administrador.")
	})
	public List<ContactoResponse> listar() {
		return contactoService.listar();
	}
}
