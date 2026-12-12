package cl.gasvolcan.api.contactos;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "contactos")
public class Contacto {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 100)
	private String nombre;

	@Column(nullable = false, length = 100)
	private String email;

	@Column(length = 30)
	private String telefono;

	@Column(nullable = false, length = 2000)
	private String mensaje;

	@Column(name = "creado_en", nullable = false)
	private Instant creadoEn;

	protected Contacto() {
	}

	public Contacto(ContactoRequest solicitud) {
		nombre = solicitud.nombre().trim();
		email = solicitud.email().trim();
		telefono = solicitud.telefono() == null || solicitud.telefono().isBlank()
				? null
				: solicitud.telefono().trim();
		mensaje = solicitud.mensaje().trim();
		creadoEn = Instant.now();
	}

	public Long getId() {
		return id;
	}

	public String getNombre() {
		return nombre;
	}

	public String getEmail() {
		return email;
	}

	public String getTelefono() {
		return telefono;
	}

	public String getMensaje() {
		return mensaje;
	}

	public Instant getCreadoEn() {
		return creadoEn;
	}
}
