package cl.gasvolcan.api.contactos;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ContactoRepository extends JpaRepository<Contacto, Long> {

	List<Contacto> findAllByOrderByCreadoEnDesc();
}
