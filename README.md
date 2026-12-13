# Gas El Volcán — API backend

API REST de productos y autenticación para el sitio web Gas El Volcán.
Implementada con Java 21, Spring Boot, Spring Security, JPA, MySQL y Flyway.

## Requisitos y base de datos

- Java 21.
- Laragon con MySQL iniciado para ejecutar la aplicación localmente.

La configuración local usa MySQL en `localhost:3306`, base de datos
`gas_el_volcan` y, por defecto, el usuario local `root` sin contraseña. La base
se crea al iniciar la aplicación si ese usuario tiene permisos. Estos valores
son solo para un entorno de desarrollo local; no reutilices una cuenta sin
contraseña en producción. Si tu instalación difiere, define `DB_URL`,
`DB_USERNAME` y `DB_PASSWORD`.

Flyway administra el esquema con migraciones SQL en
`src/main/resources/db/migration`:

- V1 crea la tabla de productos.
- V2 crea la tabla de usuarios con restricciones únicas para RUN y correo.
- V3 carga los 14 productos iniciales que no existan ya, sin duplicar sus
  códigos.
- V4 crea las tablas de selección por cuenta y del buzón de contacto.
- V5 crea el historial independiente de selecciones y sus comprobantes.

Hibernate valida el esquema y no lo modifica. H2 se utiliza únicamente en las
pruebas automatizadas; la ejecución local normal utiliza MySQL.

## Ejecutar localmente

En PowerShell, inicia MySQL desde Laragon. Desde la carpeta del backend genera
una clave JWT de al menos 32 bytes y ejecuta Spring Boot:

```powershell
$jwtSecretBytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($jwtSecretBytes)
$rng.Dispose()
$env:JWT_SECRET = [Convert]::ToBase64String($jwtSecretBytes)
.\mvnw.cmd spring-boot:run
```

`JWT_SECRET` es obligatoria; no la guardes en el repositorio ni la compartas.
La API se inicia en `http://localhost:8080`.

Para permitir el formulario desde otro origen, `CORS_ALLOWED_ORIGIN_PATTERNS`
puede contener una lista separada por comas. Por defecto permite el servidor
local de Vite (`http://localhost:5173` y `http://127.0.0.1:5173`).

Para iniciar el frontend, sigue el README del
[repositorio Gas El Volcán](https://github.com/JOTAROchl/Gas-Volcan). En
desarrollo, Vite reenvía `/api` a esta API local.

## Arquitectura

Las operaciones siguen la separación Controlador → Servicio → Repositorio y
persisten las entidades de productos y usuarios en MySQL. Las migraciones
Flyway versionan el esquema.

## Autenticación y permisos

- `POST /api/auth/registro`: registra una cuenta de cliente. Valida RUN, correo
  y contraseña; el RUN y el correo deben ser únicos. La contraseña se guarda
  con hash BCrypt.
- `POST /api/auth/login`: valida las credenciales y devuelve un JWT firmado
  con rol y vencimiento de 15 minutos.
- El registro público nunca permite asignar el rol Administrador.
- `GET` de productos es público. `POST`, `PUT` y `DELETE` requieren un JWT de
  una cuenta con rol `ADMINISTRADOR`; la autorización se valida en el backend.

No se crea una cuenta administradora automáticamente. Para un entorno local,
registra primero la cuenta del responsable y, con acceso autorizado a MySQL,
asigna el rol:

```sql
UPDATE usuarios
SET rol = 'ADMINISTRADOR'
WHERE email = '<correo-del-administrador>';
```

Luego cierra la sesión e inicia sesión de nuevo para recibir un token con el
rol actualizado. Nunca publiques credenciales ni habilites la asignación del
rol de administrador en el formulario público.

## Endpoints

| Método | Ruta | Acceso | Propósito |
|---|---|---|---|
| `POST` | `/api/auth/registro` | Público | Registrar un cliente |
| `POST` | `/api/auth/login` | Público | Autenticar y obtener JWT |
| `POST` | `/api/auth/refresh` | JWT válido | Emitir un nuevo JWT para la misma cuenta |
| `GET` | `/api/productos` | Público | Listar productos |
| `GET` | `/api/productos/{codigo}` | Público | Consultar un producto |
| `POST` | `/api/productos` | Administrador | Crear un producto; el código lo genera el backend |
| `PUT` | `/api/productos/{codigo}` | Administrador | Actualizar un producto |
| `DELETE` | `/api/productos/{codigo}` | Administrador | Eliminar un producto |
| `GET` | `/api/seleccion` | Cliente autenticado | Consultar la selección de la cuenta |
| `POST` | `/api/seleccion` | Cliente autenticado | Agregar unidades de un producto a la selección |
| `DELETE` | `/api/seleccion/{codigoProducto}` | Cliente autenticado | Quitar un producto de la selección |
| `DELETE` | `/api/seleccion` | Cliente autenticado | Vaciar la selección |
| `GET` | `/api/selecciones` | Cliente autenticado / Administrador | Consultar las selecciones propias o todas |
| `POST` | `/api/selecciones` | Cliente autenticado | Crear una selección histórica ficticia |
| `GET` | `/api/selecciones/{id}` | Propietario / Administrador | Consultar una selección por identificador |
| `PUT` | `/api/selecciones/{id}` | Propietario / Administrador | Actualizar productos, pago o estado |
| `DELETE` | `/api/selecciones/{id}` | Propietario / Administrador | Eliminar una selección del historial |
| `POST` | `/api/contactos` | Público | Enviar una consulta de contacto |
| `GET` | `/api/contactos` | Administrador | Consultar los mensajes recibidos |

Los errores de validación responden `400`, la falta de autenticación `401`, los
permisos insuficientes `403`, un recurso inexistente `404` y los conflictos de
datos `409`.

## Swagger / OpenAPI

Con la API iniciada:

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- Especificación OpenAPI: `http://localhost:8080/v3/api-docs`

Documentación backend adicional:

- [Documentación de APIs](docs/DOCUMENTACION_APIS.md)
- [APIs e integración](docs/API_INTEGRACION.md)
- [Cobertura de testing](docs/COBERTURA_TESTING.md)

Para probar operaciones administrativas en Swagger, usa **Authorize** con
`Bearer <token>` obtenido mediante el inicio de sesión.

## Alcance actual y límites

La API ofrece el catálogo, la autenticación, la selección, el historial de selecciones y el formulario de
contacto. El frontend debe enviar el JWT al usar la selección; las operaciones
administrativas de productos y la consulta de mensajes de contacto requieren un
JWT de administrador. La selección es independiente por cuenta y no reserva
stock ni constituye una compra. El historial `/api/selecciones` sí conserva
comprobantes independientes con estados y métodos de pago ficticios; no cobra
ni desconta stock. Los clientes gestionan sus propios registros y los
administradores pueden consultar y actualizar todos. El formulario de contacto almacena consultas
para revisión administrativa; no envía correos ni crea pedidos o reservas.

La configuración local utiliza el proxy de Vite. Si frontend y API se
despliegan en orígenes distintos, configura CORS para los orígenes permitidos y
HTTPS antes de publicar.

## Pruebas

```powershell
.\mvnw.cmd test
```
