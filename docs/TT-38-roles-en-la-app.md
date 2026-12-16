# TT-38 · Roles aplicados en la app

La matriz de permisos está en [TT-34-roles.md](TT-34-roles.md). Aquí se explica **qué cambia en la app según el rol** de la sesión iniciada. La sesión guarda el rol y sus permisos (los entrega `usuarios-service` al iniciar sesión).

## Qué se aplica

| Permiso | Qué controla en la app |
|---|---|
| `EVALUAR_DISPOSITIVOS` | Pestaña *Mis acciones*; rutas de dispositivos, evaluación e historial |
| `CREAR_SOLICITUDES` | Botón *Nueva solicitud* (y el acceso a Solicitudes desde Perfil) |
| `ATENDER_SOLICITUDES` | En el detalle de una solicitud: cambiar estado y eliminar. Sin el permiso se ve un aviso |
| `GESTIONAR_USUARIOS` | Botón *Gestión de usuarios* en Perfil y la pantalla completa |

Perfil muestra además **"Tu rol puede:"** con la lista de permisos del rol.

Si alguien llega a una ruta sin permiso (por ejemplo, tras cambiar de cuenta), la navegación lo devuelve a Inicio (`AccesoPorRol.permisoRequerido`). El servicio es la protección real: aunque se mostrara el botón, `usuarios-service` responde **403** si el rol no tiene permiso.

## Gestión de usuarios (solo administrador)

Perfil → **Gestión de usuarios**:

- Lista de cuentas con su rol y si están activas; filtro por rol.
- **Cambiar rol** (menú con los 4 roles), **Activar / Desactivar** y **Eliminar** (con confirmación).
- Las reglas las aplica el servicio y su mensaje se muestra tal cual: *debe quedar al menos un administrador activo* y *no puedes eliminar tu propia cuenta* (el botón además queda deshabilitado en tu propia tarjeta).
- Una cuenta desactivada no puede iniciar sesión.

| Acción | Endpoint (cabecera `X-Usuario-Id`) |
|---|---|
| Listar | `GET /api/usuarios` |
| Cambiar rol o estado | `PUT /api/usuarios/{id}` |
| Eliminar | `DELETE /api/usuarios/{id}` |

## Qué falta (otras tareas)

- `VER_TODAS_LAS_SOLICITUDES` y `REASIGNAR_SOLICITUDES`: `solicitudes-service` todavía no distingue quién creó cada solicitud, así que no hay una "cola" distinta por rol. Hoy todas las cuentas ven la misma lista.
- `GESTIONAR_CONTENIDOS`: se aplica con el formulario de contenidos (TT-39).

## Cómo probarlo

| Cuenta (clave `Demo1234`) | Qué debe verse |
|---|---|
| `usuario@tiotec.cl` | Perfil sin *Gestión de usuarios*; en el detalle de una solicitud no puede cambiar estado |
| `tecnico@tiotec.cl` | Puede cambiar el estado de las solicitudes; sin *Gestión de usuarios* |
| `supervisor@tiotec.cl` | Igual que técnico (más permisos de supervisión que se aplicarán con TT-40) |
| `admin@tiotec.cl` | Perfil → *Gestión de usuarios*: cambiar un rol, desactivar y eliminar una cuenta |

Prueba la regla del último administrador: con `admin@tiotec.cl` intenta cambiar su propio rol a Usuario; el servicio debe responder que tiene que quedar al menos un administrador activo.

## Pruebas

`AccesoPorRolTest`, `UsuariosAdminRepositoryTest`, `UsuariosAdminViewModelTest` (JVM).
