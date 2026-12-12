package cl.gasvolcan.api.contactos;

import java.time.Instant;

public record ContactoResponse(
		Long id,
		String nombre,
		String email,
		String telefono,
		String mensaje,
		Instant creadoEn) {

	public static ContactoResponse desde(Contacto contacto) {
		return new ContactoResponse(
				contacto.getId(),
				contacto.getNombre(),
				contacto.getEmail(),
				contacto.getTelefono(),
				contacto.getMensaje(),
				contacto.getCreadoEn());
	}
}
