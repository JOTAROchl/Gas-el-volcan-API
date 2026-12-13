# APIs e integración backend

## Arquitectura

El backend sigue la separación:

```text
Controlador REST -> Servicio -> Repositorio JPA -> MySQL
```

Las entidades se mapearon con JPA y los cambios de esquema se gestionan con
Flyway. El frontend debe comunicarse mediante HTTP/JSON y enviar el JWT en
operaciones autenticadas.

## Flujos principales

### Registro e inicio de sesión

1. El cliente registra o inicia sesión mediante `/api/auth/*`.
2. La API valida RUN, correo, contraseña o credenciales.
3. El backend entrega `accessToken`, tipo Bearer y duración.
4. El frontend conserva la sesión y agrega el token a las solicitudes protegidas.
5. `/api/auth/refresh` permite renovar un JWT todavía válido.

### Catálogo

1. `GET /api/productos` es público.
2. Las operaciones de escritura requieren `ROLE_ADMINISTRADOR`.
3. Spring Security rechaza clientes autenticados sin permiso y rechaza usuarios
   anónimos en operaciones protegidas.

### Historial de selección

1. El cliente crea `/api/selecciones` con productos y método ficticio.
2. El backend comprueba el usuario asociado al subject del JWT y valida stock.
3. El cliente consulta o modifica solo sus propias selecciones.
4. Un administrador puede consultar todas las selecciones y actualizar estado.
5. Ninguna operación cobra, reserva stock o se comunica con un proveedor de pago.

### Contacto

`POST /api/contactos` es público y persiste consultas. `GET /api/contactos`
requiere administrador. El backend no envía correos.

## Seguridad

- Contraseñas almacenadas con BCrypt.
- JWT firmado HMAC HS256.
- Issuer validado.
- Sesiones sin estado en el servidor.
- CORS configurable mediante `CORS_ALLOWED_ORIGIN_PATTERNS`.
- SQL administrado por JPA/Flyway.
