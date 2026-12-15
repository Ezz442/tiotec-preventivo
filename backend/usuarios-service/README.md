# usuarios-service · usuarios, login y roles (TT-35)

Tercer microservicio propio de **TíoTec Preventivo** (junto a [`solicitudes-service`](../solicitudes-service/README.md) y [`dispositivos-service`](../dispositivos-service/README.md)). Spring Boot 3.5 (Java 17+), MySQL propia y API REST. Resuelve **registro, inicio de sesión, recuperación de contraseña, edición de perfil y roles** (ver [`docs/TT-34-roles.md`](../../docs/TT-34-roles.md)).

> Todos los datos son ficticios. Las contraseñas se guardan con **BCrypt** y nunca salen por la API.

## Ejecutar

```bash
# Windows PowerShell; en Linux/macOS usar export DB_USER=root
$env:DB_USER = "root"
$env:DB_PASSWORD = "<tu clave de MySQL>"

cd backend/usuarios-service
mvn spring-boot:run        # http://localhost:8083
mvn test                   # H2 en memoria, no necesita MySQL
```

- Base **`tiotec_usuarios`**: se crea sola. Sin MySQL: `mvn spring-boot:run -Dspring-boot.run.profiles=h2`.
- Al arrancar con la tabla vacía se crean 4 **usuarios de prueba** (uno por rol), clave `Demo1234`: `admin@tiotec.cl`, `supervisor@tiotec.cl`, `tecnico@tiotec.cl`, `usuario@tiotec.cl`. Se desactiva con `tiotec.semilla.activa=false`.
- Desde el emulador: `http://10.0.2.2:8083/` (o `adb reverse tcp:8083 tcp:8083` y `localhost`).

## Arquitectura

```
cl.duoc.tiotec.usuarios
├── controller/   UsuarioController      HTTP ↔ servicio
├── service/      UsuarioService         reglas, roles y transacciones
├── repository/   UsuarioRepository      Spring Data JPA
├── model/        Usuario, Rol, Permiso  entidad y roles (cada Rol declara sus permisos)
├── dto/          *Request / UsuarioResponse
├── config/       UsuariosDePrueba       usuarios ficticios iniciales
└── exception/    ApiExceptionHandler    un solo formato de error (400, 401, 403, 404, 409)
```

**Entidad `Usuario`:** `id`, `nombre`, `correo` (único, en minúsculas), `contrasenaHash`, `rol`, `activo`, `codigoRecuperacionHash`, `codigoExpiraEn`, `creadoEn`, `actualizadoEn`.

## Endpoints

Los marcados con **cabecera** requieren `X-Usuario-Id: <id del login>`.

| Método | Ruta | Quién | Descripción |
|---|---|---|---|
| POST | `/api/usuarios/registro` | público | Crea cuenta con rol `USUARIO` (201) |
| POST | `/api/usuarios/login` | público | Devuelve el usuario con rol y permisos; 401 si los datos no coinciden, 403 si está desactivado |
| POST | `/api/usuarios/recuperacion` | público | Genera un código de 6 dígitos (10 min). Devuelve `codigoDemo` solo si la cuenta existe, porque el proyecto no envía correos |
| POST | `/api/usuarios/recuperacion/confirmar` | público | Cambia la contraseña con correo + código + nueva (204; 409 si el código es incorrecto, vencido o ya usado) |
| GET | `/api/usuarios/{id}` | cabecera: el mismo usuario o administrador | Ver perfil |
| PUT | `/api/usuarios/{id}/perfil` | cabecera: el mismo usuario o administrador | Editar nombre y correo |
| PATCH | `/api/usuarios/{id}/contrasena` | cabecera: solo el dueño | Cambiar contraseña (pide la actual) |
| GET | `/api/usuarios?rol=` | cabecera: administrador | Listar, con filtro opcional por rol |
| POST | `/api/usuarios` | cabecera: administrador | Crear usuario con rol y contraseña |
| PUT | `/api/usuarios/{id}` | cabecera: administrador | Editar datos, rol y estado |
| DELETE | `/api/usuarios/{id}` | cabecera: administrador | Eliminar (no a sí mismo ni al último administrador) |

**Validaciones** (mismas que usará la app): nombre 2 a 40 caracteres; correo válido; contraseña de 8 a 64 caracteres con letras y números; código de 6 dígitos.

**Errores:** formato único `{timestamp, status, error, mensaje, ruta, campos?}`. 400 datos inválidos, 401 sin identificar o credenciales incorrectas, 403 el rol no permite la acción, 404 no existe, 409 regla de negocio (correo repetido, último administrador, código inválido).

## Pruebas

`mvn test` ejecuta `UsuarioControllerTest` (registro, validaciones, login, cuenta desactivada, recuperación completa, perfil, cambio de contraseña, permisos por rol y reglas del último administrador).

## Limitación conocida

Se identifica a quien llama con `X-Usuario-Id`, sin tokens firmados. Sirve para demostrar roles en la defensa; un sistema real usaría JWT.
