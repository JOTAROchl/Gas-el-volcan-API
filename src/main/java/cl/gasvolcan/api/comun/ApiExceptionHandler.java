package cl.gasvolcan.api.comun;

import cl.gasvolcan.api.auth.ConflictoRegistroException;
import cl.gasvolcan.api.auth.CredencialesInvalidasException;
import cl.gasvolcan.api.auth.DatosRegistroInvalidosException;
import cl.gasvolcan.api.seleccion.DatosSeleccionInvalidosException;
import cl.gasvolcan.api.selecciones.DatosSeleccionHistorialInvalidosException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@RestControllerAdvice
public class ApiExceptionHandler {

	@ExceptionHandler(RecursoNoEncontradoException.class)
	public ResponseEntity<ProblemDetail> manejarNoEncontrado(
			RecursoNoEncontradoException excepcion) {
		ProblemDetail detalle = ProblemDetail.forStatusAndDetail(
				HttpStatus.NOT_FOUND,
				excepcion.getMessage());
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(detalle);
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ProblemDetail> manejarValidacion(
			MethodArgumentNotValidException excepcion) {
		List<String> errores = excepcion.getBindingResult().getFieldErrors().stream()
				.map(error -> error.getField() + ": " + error.getDefaultMessage())
				.toList();
		ProblemDetail detalle = ProblemDetail.forStatusAndDetail(
				HttpStatus.BAD_REQUEST,
				"Revisa los datos enviados.");
		detalle.setProperty("errores", errores);
		return ResponseEntity.badRequest().body(detalle);
	}

	@ExceptionHandler(DatosRegistroInvalidosException.class)
	public ResponseEntity<ProblemDetail> manejarDatosRegistroInvalidos(
			DatosRegistroInvalidosException excepcion) {
		ProblemDetail detalle = ProblemDetail.forStatusAndDetail(
				HttpStatus.BAD_REQUEST,
				excepcion.getMessage());
		return ResponseEntity.badRequest().body(detalle);
	}

	@ExceptionHandler(DatosSeleccionInvalidosException.class)
	public ResponseEntity<ProblemDetail> manejarDatosSeleccionInvalidos(
			DatosSeleccionInvalidosException excepcion) {
		ProblemDetail detalle = ProblemDetail.forStatusAndDetail(
				HttpStatus.BAD_REQUEST,
				excepcion.getMessage());
		return ResponseEntity.badRequest().body(detalle);
	}

	@ExceptionHandler(DatosSeleccionHistorialInvalidosException.class)
	public ResponseEntity<ProblemDetail> manejarDatosSeleccionHistorialInvalidos(
			DatosSeleccionHistorialInvalidosException excepcion) {
		ProblemDetail detalle = ProblemDetail.forStatusAndDetail(
				HttpStatus.BAD_REQUEST,
				excepcion.getMessage());
		return ResponseEntity.badRequest().body(detalle);
	}

	@ExceptionHandler(ConflictoRegistroException.class)
	public ResponseEntity<ProblemDetail> manejarConflictoRegistro(
			ConflictoRegistroException excepcion) {
		ProblemDetail detalle = ProblemDetail.forStatusAndDetail(
				HttpStatus.CONFLICT,
				excepcion.getMessage());
		return ResponseEntity.status(HttpStatus.CONFLICT).body(detalle);
	}

	@ExceptionHandler(CredencialesInvalidasException.class)
	public ResponseEntity<ProblemDetail> manejarCredencialesInvalidas(
			CredencialesInvalidasException excepcion) {
		ProblemDetail detalle = ProblemDetail.forStatusAndDetail(
				HttpStatus.UNAUTHORIZED,
				excepcion.getMessage());
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(detalle);
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<ProblemDetail> manejarConflicto(
			DataIntegrityViolationException excepcion) {
		ProblemDetail detalle = ProblemDetail.forStatusAndDetail(
				HttpStatus.CONFLICT,
				"No se pudo guardar por un conflicto de datos.");
		return ResponseEntity.status(HttpStatus.CONFLICT).body(detalle);
	}

	@ExceptionHandler(AccessDeniedException.class)
	public ResponseEntity<ProblemDetail> manejarAccesoDenegado(
			AccessDeniedException excepcion) {
		ProblemDetail detalle = ProblemDetail.forStatusAndDetail(
				HttpStatus.FORBIDDEN,
				excepcion.getMessage());
		return ResponseEntity.status(HttpStatus.FORBIDDEN).body(detalle);
	}
}
