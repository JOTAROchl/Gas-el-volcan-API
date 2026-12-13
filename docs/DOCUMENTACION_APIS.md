# Documentación de APIs

## Autenticación

Todos los endpoints protegidos reciben el encabezado:

```http
Authorization: Bearer <accessToken>
```

Los tokens JWT tienen el issuer `gas-el-volcan-api`, duración de 15 minutos y
el rol del usuario en el claim `roles`.

| Método | Ruta | Acceso | Respuesta |
|---|---|---|---|
| POST | `/api/auth/registro` | Público | `201` con token y usuario |
| POST | `/api/auth/login` | Público | `200` con token y usuario |
| POST | `/api/auth/refresh` | JWT válido | `200` con token renovado |

## Productos

| Método | Ruta | Acceso | Respuesta |
|---|---|---|---|
| GET | `/api/productos` | Público | `200` con catálogo |
| GET | `/api/productos/{codigo}` | Público | `200` o `404` |
| POST | `/api/productos` | Administrador | `201` |
| PUT | `/api/productos/{codigo}` | Administrador | `200` |
| DELETE | `/api/productos/{codigo}` | Administrador | `204` |

## Selección actual

La selección es una colección temporal asociada al cliente autenticado.

| Método | Ruta | Acceso | Respuesta |
|---|---|---|---|
| GET | `/api/seleccion` | Cliente autenticado | `200` |
| POST | `/api/seleccion` | Cliente autenticado | `200` |
| DELETE | `/api/seleccion/{codigoProducto}` | Cliente autenticado | `204` |
| DELETE | `/api/seleccion` | Cliente autenticado | `204` |

## Historial de selecciones

Estas operaciones crean comprobantes ficticios independientes del carrito
temporal. No procesan pagos ni descuentan stock.

| Método | Ruta | Acceso | Respuesta |
|---|---|---|---|
| GET | `/api/selecciones` | Propio usuario / administrador | `200` |
| POST | `/api/selecciones` | Cliente autenticado | `201` |
| GET | `/api/selecciones/{id}` | Propietario / administrador | `200` |
| PUT | `/api/selecciones/{id}` | Propietario / administrador | `200` |
| DELETE | `/api/selecciones/{id}` | Propietario / administrador | `204` |

Métodos ficticios permitidos: `EFECTIVO`, `TRANSFERENCIA`, `TARJETA`.
Estados permitidos: `PENDIENTE`, `CONFIRMADA`, `CANCELADA`, `COMPLETADA`.

## Contacto

| Método | Ruta | Acceso | Respuesta |
|---|---|---|---|
| POST | `/api/contactos` | Público | `201` |
| GET | `/api/contactos` | Administrador | `200` |

## Respuestas de error

- `400`: datos inválidos.
- `401`: token ausente, vencido o inválido.
- `403`: usuario autenticado sin permisos.
- `404`: recurso inexistente.
- `409`: conflicto de datos.

Swagger se encuentra en `/swagger-ui/index.html` y la especificación OpenAPI
en `/v3/api-docs`.
