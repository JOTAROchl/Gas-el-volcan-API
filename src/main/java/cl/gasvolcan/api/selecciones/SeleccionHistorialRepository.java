package cl.gasvolcan.api.selecciones;

import cl.gasvolcan.api.usuarios.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SeleccionHistorialRepository extends JpaRepository<SeleccionHistorial, Long> {
	List<SeleccionHistorial> findAllByUsuarioOrderByCreadoEnDesc(Usuario usuario);
	List<SeleccionHistorial> findAllByOrderByCreadoEnDesc();
}
