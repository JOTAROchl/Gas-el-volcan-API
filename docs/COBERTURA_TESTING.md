# Cobertura de testing backend

## Comando

```powershell
.\mvnw.cmd test
```

Las pruebas usan Spring Boot Test, MockMvc y H2, sin requerir MySQL local.
Flyway aplica las migraciones V1 a V5 en el esquema de prueba.

## Casos cubiertos

### Productos

- Lectura pública del catálogo.
- Prohibición de escritura para usuarios anónimos y clientes.
- CRUD completo para administrador.
- Actualización de selección local ante cambios de catálogo.
- Configuración de autenticación.

### Usuarios y JWT

- Registro con datos válidos.
- Validación de RUN.
- Rechazo de duplicados.
- Inicio de sesión válido e inválido.
- Renovación de JWT válido.
- Prohibición de `/refresh` sin autenticación.
- Acceso administrativo denegado a clientes.

### Selección y carrito temporal

- Aislamiento entre cuentas.
- Validación de stock.
- Agregado y retiro de productos.
- Vaciado de selección.
- Persistencia e integridad referencial.

### Historial de selecciones

- Creación ficticia con productos y método de pago.
- Cálculo de total.
- Consulta propia por cliente.
- Prohibición de consulta de otro usuario.
- Consulta global y actualización administrativa.
- Eliminación por propietario o administrador.

### Contacto

- Recepción pública.
- Validación de campos.
- Rechazo público del buzón.
- Consulta restringida a administrador.
- CORS desde el origen de Vite.

### OpenAPI

- Exposición de rutas de selección, historial, contacto y autenticación.
