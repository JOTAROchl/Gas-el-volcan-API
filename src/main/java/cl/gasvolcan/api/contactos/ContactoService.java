package cl.gasvolcan.api.contactos;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ContactoService {

	private final ContactoRepository contactoRepository;

	public ContactoService(ContactoRepository contactoRepository) {
		this.contactoRepository = contactoRepository;
	}

	public ContactoResponse crear(ContactoRequest solicitud) {
		return ContactoResponse.desde(contactoRepository.save(new Contacto(solicitud)));
	}

	@Transactional(readOnly = true)
	public List<ContactoResponse> listar() {
		return contactoRepository.findAllByOrderByCreadoEnDesc().stream()
				.map(ContactoResponse::desde)
				.toList();
	}
}
