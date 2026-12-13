package cl.gasvolcan.api.seleccion;

import cl.gasvolcan.api.contactos.ContactoRepository;
import cl.gasvolcan.api.productos.Producto;
import cl.gasvolcan.api.productos.ProductoRepository;
import cl.gasvolcan.api.productos.ProductoRequest;
import cl.gasvolcan.api.selecciones.SeleccionHistorialRepository;
import cl.gasvolcan.api.usuarios.RolUsuario;
import cl.gasvolcan.api.usuarios.Usuario;
import cl.gasvolcan.api.usuarios.UsuarioRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SeleccionContactoApiTests {

	private static final String PRODUCTO_CODIGO = "TEST-GLP";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private SeleccionRepository seleccionRepository;

	@Autowired
	private ContactoRepository contactoRepository;

	@Autowired
	private SeleccionHistorialRepository seleccionHistorialRepository;

	@Autowired
	private ProductoRepository productoRepository;

	@Autowired
	private UsuarioRepository usuarioRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@BeforeEach
	void limpiarDatos() {
		seleccionRepository.deleteAll();
		seleccionHistorialRepository.deleteAll();
		contactoRepository.deleteAll();
		productoRepository.deleteAll();
		usuarioRepository.deleteAll();
	}

	@Test
	void persisteSeleccionPorCuentaYValidaStock() throws Exception {
		productoRepository.saveAndFlush(new Producto(PRODUCTO_CODIGO, new ProductoRequest(
				"Cilindros de Gas",
				"Cilindro de prueba",
				"Producto para pruebas.",
				"Unidad",
				new BigDecimal("12000"),
				new BigDecimal("11000"),
				10,
				"/images/prueba.jpg")));
		String token = registrarCliente("12345678-5", "camila@ejemplo.cl");
		String otroToken = registrarCliente("11111111-1", "otra@ejemplo.cl");

		mockMvc.perform(get("/api/seleccion"))
				.andExpect(status().isUnauthorized());
		mockMvc.perform(post("/api/seleccion")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"codigoProducto":"TEST-GLP","cantidad":3}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.cantidad").value(3))
				.andExpect(jsonPath("$.nombreProducto").value("Cilindro de prueba"));

		mockMvc.perform(post("/api/seleccion")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"codigoProducto":"TEST-GLP","cantidad":2}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.cantidad").value(5));

		mockMvc.perform(post("/api/seleccion")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"codigoProducto":"TEST-GLP","cantidad":6}
								"""))
				.andExpect(status().isBadRequest());

		mockMvc.perform(get("/api/seleccion")
						.header("Authorization", "Bearer " + otroToken))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isEmpty());

		mockMvc.perform(delete("/api/seleccion/{codigo}", PRODUCTO_CODIGO)
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isNoContent());
		mockMvc.perform(get("/api/seleccion")
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isEmpty());
	}

	@Test
	void recibeConsultasPublicasYRestringeElBuzonAAdministradores() throws Exception {
		mockMvc.perform(post("/api/contactos")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "nombre":"Camila Soto",
								  "email":"camila@ejemplo.cl",
								  "telefono":"+56912345678",
								  "mensaje":"Quisiera conocer los horarios de atención."
								}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.email").value("camila@ejemplo.cl"));

		mockMvc.perform(get("/api/contactos"))
				.andExpect(status().isUnauthorized());

		String tokenCliente = registrarCliente("12345678-5", "camila@ejemplo.cl");
		mockMvc.perform(get("/api/contactos")
						.header("Authorization", "Bearer " + tokenCliente))
				.andExpect(status().isForbidden());

		String tokenAdmin = crearAdminYObtenerToken();
		mockMvc.perform(get("/api/contactos")
						.header("Authorization", "Bearer " + tokenAdmin))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].mensaje").value(
						"Quisiera conocer los horarios de atención."));
	}

	@Test
	void validaContactoYExponeEndpointsEnOpenApi() throws Exception {
		mockMvc.perform(post("/api/contactos")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"nombre":"","email":"correo-invalido","mensaje":""}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errores").isArray());

		mockMvc.perform(get("/v3/api-docs"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.paths['/api/seleccion'].get").exists())
				.andExpect(jsonPath("$.paths['/api/seleccion'].post").exists())
				.andExpect(jsonPath("$.paths['/api/selecciones'].get").exists())
				.andExpect(jsonPath("$.paths['/api/selecciones'].post").exists())
				.andExpect(jsonPath("$.paths['/api/selecciones/{id}'].get").exists())
				.andExpect(jsonPath("$.paths['/api/selecciones/{id}'].put").exists())
				.andExpect(jsonPath("$.paths['/api/selecciones/{id}'].delete").exists())
				.andExpect(jsonPath("$.paths['/api/auth/refresh'].post").exists())
				.andExpect(jsonPath("$.paths['/api/contactos'].post").exists())
				.andExpect(jsonPath("$.paths['/api/contactos'].get").exists());
	}

	@Test
	void renuevaJwtValidoYNiegaOperacionesSinPermiso() throws Exception {
		String tokenCliente = registrarCliente("12345678-5", "camila@ejemplo.cl");

		mockMvc.perform(post("/api/auth/refresh")
						.header("Authorization", "Bearer " + tokenCliente))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.accessToken").isString())
				.andExpect(jsonPath("$.expiresIn").value(900));

		mockMvc.perform(post("/api/auth/refresh"))
				.andExpect(status().isUnauthorized());

		mockMvc.perform(post("/api/productos")
						.header("Authorization", "Bearer " + tokenCliente)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "codigo":"NO-AUTORIZADO",
								  "nombre":"Producto bloqueado",
								  "categoria":"Prueba",
								  "descripcion":"No debe crearse.",
								  "unidad":"Unidad",
								  "precioResidencial":1000,
								  "precioComercial":900,
								  "stock":1,
								  "imagen":"prueba.jpg"
								}
								"""))
				.andExpect(status().isForbidden());
	}

	@Test
	void creaHistorialDeSeleccionYAplicaPermisos() throws Exception {
		productoRepository.saveAndFlush(new Producto(PRODUCTO_CODIGO, new ProductoRequest(
				"Cilindro",
				"Cilindro histórico",
				"Producto de prueba.",
				"Unidad",
				new BigDecimal("12000"),
				new BigDecimal("11000"),
				10,
				"/images/historico.jpg")));
		String tokenCliente = registrarCliente("12345678-5", "camila@ejemplo.cl");
		String otroToken = registrarCliente("11111111-1", "otra@ejemplo.cl");
		String tokenAdmin = crearAdminYObtenerToken();

		MvcResult resultado = mockMvc.perform(post("/api/selecciones")
						.header("Authorization", "Bearer " + tokenCliente)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "metodoPago":"TRANSFERENCIA",
								  "direccionEntrega":"Av. Central 123",
								  "items":[{"codigoProducto":"TEST-GLP","cantidad":2}]
								}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.estado").value("PENDIENTE"))
				.andExpect(jsonPath("$.metodoPago").value("TRANSFERENCIA"))
				.andExpect(jsonPath("$.total").value(24000))
				.andExpect(jsonPath("$.items[0].nombreProducto").value("Cilindro histórico"))
				.andReturn();
		int id = JsonPath.read(resultado.getResponse().getContentAsString(), "$.id");

		mockMvc.perform(get("/api/selecciones")
						.header("Authorization", "Bearer " + tokenCliente))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", org.hamcrest.Matchers.hasSize(1)));

		mockMvc.perform(get("/api/selecciones/{id}", id)
						.header("Authorization", "Bearer " + otroToken))
				.andExpect(status().isForbidden());

		mockMvc.perform(get("/api/selecciones")
						.header("Authorization", "Bearer " + tokenAdmin))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", org.hamcrest.Matchers.hasSize(1)));

		mockMvc.perform(put("/api/selecciones/{id}", id)
						.header("Authorization", "Bearer " + tokenAdmin)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "metodoPago":"EFECTIVO",
								  "direccionEntrega":"Av. Nueva 456",
								  "estado":"COMPLETADA",
								  "items":[{"codigoProducto":"TEST-GLP","cantidad":1}]
								}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.estado").value("COMPLETADA"))
				.andExpect(jsonPath("$.total").value(12000));

		mockMvc.perform(delete("/api/selecciones/{id}", id)
						.header("Authorization", "Bearer " + tokenCliente))
				.andExpect(status().isNoContent());

		mockMvc.perform(get("/api/selecciones/{id}", id)
						.header("Authorization", "Bearer " + tokenAdmin))
				.andExpect(status().isNotFound());
	}

	@Test
	void permiteContactoDesdeElOrigenVite() throws Exception {
		mockMvc.perform(options("/api/contactos")
						.header("Origin", "http://localhost:5173")
						.header("Access-Control-Request-Method", "POST")
						.header("Access-Control-Request-Headers", "content-type"))
				.andExpect(status().isOk())
				.andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));

		mockMvc.perform(post("/api/contactos")
						.header("Origin", "http://localhost:5173")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "nombre":"Camila Soto",
								  "email":"camila@ejemplo.cl",
								  "mensaje":"Mensaje desde el frontend."
								}
								"""))
				.andExpect(status().isCreated())
				.andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"))
				.andExpect(jsonPath("$.mensaje").value("Mensaje desde el frontend."));
	}

	private String registrarCliente(String run, String email) throws Exception {
		MvcResult resultado = mockMvc.perform(post("/api/auth/registro")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "run":"%s",
								  "nombre":"Camila",
								  "apellidos":"Soto",
								  "email":"%s",
								  "password":"Cliente1234",
								  "region":"Región Metropolitana",
								  "comuna":"Santiago",
								  "direccion":"Av. Central 123"
								}
								""".formatted(run, email)))
				.andExpect(status().isCreated())
				.andReturn();
		return JsonPath.read(resultado.getResponse().getContentAsString(), "$.accessToken");
	}

	private String crearAdminYObtenerToken() throws Exception {
		usuarioRepository.saveAndFlush(new Usuario(
				"22222222-2",
				"Administrador",
				"Demo",
				"admin@gasvolcan.cl",
				passwordEncoder.encode("Admin1234"),
				RolUsuario.ADMINISTRADOR,
				null,
				null,
				null));
		MvcResult resultado = mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"email":"admin@gasvolcan.cl","password":"Admin1234"}
								"""))
				.andExpect(status().isOk())
				.andReturn();
		return JsonPath.read(resultado.getResponse().getContentAsString(), "$.accessToken");
	}
}
