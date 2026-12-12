package cl.gasvolcan.api.seleccion;

import cl.gasvolcan.api.productos.Producto;
import cl.gasvolcan.api.usuarios.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SeleccionRepository extends JpaRepository<SeleccionItem, Long> {

	List<SeleccionItem> findAllByUsuarioOrderByIdAsc(Usuario usuario);

	Optional<SeleccionItem> findByUsuarioAndProducto(Usuario usuario, Producto producto);

	Optional<SeleccionItem> findByUsuarioAndProducto_Codigo(
			Usuario usuario,
			String codigoProducto);

	void deleteByUsuarioAndProducto_Codigo(Usuario usuario, String codigoProducto);

	void deleteAllByUsuario(Usuario usuario);
}
