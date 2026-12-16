# TT-34 · Roles y permisos

La EFT exige **al menos 4 roles con privilegios diferenciados**. Se definen en el microservicio `usuarios-service` (enum `Rol`, cada rol declara sus `Permiso`) y la app los usa para mostrar u ocultar pantallas.

## Roles

| Rol | Quién es en el caso TíoTec | Cómo se obtiene |
|---|---|---|
| **USUARIO** | Persona que evalúa sus dispositivos y pide ayuda | Registro público (siempre entra con este rol) |
| **TECNICO** | Atiende las solicitudes de asistencia | Lo asigna un administrador |
| **SUPERVISOR** | Revisa todas las solicitudes y las reasigna | Lo asigna un administrador |
| **ADMINISTRADOR** | Gestiona usuarios, roles y contenidos | Usuario de prueba o lo asigna otro administrador |

## Matriz de permisos

| Permiso | USUARIO | TECNICO | SUPERVISOR | ADMINISTRADOR |
|---|:-:|:-:|:-:|:-:|
| `EVALUAR_DISPOSITIVOS` (evaluación guiada, resultados, acciones) | ✅ | ✅ | ✅ | ✅ |
| `CREAR_SOLICITUDES` | ✅ | ✅ | ✅ | ✅ |
| `ATENDER_SOLICITUDES` (cambiar estado) | — | ✅ | ✅ | ✅ |
| `VER_TODAS_LAS_SOLICITUDES` | — | — | ✅ | ✅ |
| `REASIGNAR_SOLICITUDES` | — | — | ✅ | ✅ |
| `GESTIONAR_CONTENIDOS` (formulario de contenidos, TT-39) | — | — | — | ✅ |
| `GESTIONAR_USUARIOS` (listar, crear, cambiar rol, desactivar, eliminar) | — | — | — | ✅ |

Todos los roles pueden además ver y editar **su propio perfil**, cambiar su contraseña y recuperarla.

## Reglas

- Nadie elige su propio rol al registrarse: el registro público crea siempre `USUARIO`.
- Debe quedar **al menos un administrador activo**: no se puede degradar, desactivar ni eliminar al último.
- Un administrador no puede eliminar su propia cuenta.
- Una cuenta desactivada no puede iniciar sesión.

## Qué ve cada rol en la app (TT-38)

| Pantalla | USUARIO | TECNICO | SUPERVISOR | ADMINISTRADOR |
|---|:-:|:-:|:-:|:-:|
| Inicio, Mis dispositivos, Evaluación, Resultados, Mis acciones, Aprende, Historial | ✅ | ✅ | ✅ | ✅ |
| Perfil y Solicitudes propias | ✅ | ✅ | ✅ | ✅ |
| Cambiar estado de solicitudes (TT-38) | — | ✅ | ✅ | ✅ |
| Todas las solicitudes y reasignación (pendiente, ver [TT-38](TT-38-roles-en-la-app.md)) | — | — | ✅ | ✅ |
| Gestión de usuarios (TT-38) y contenidos (TT-39) | — | — | — | ✅ |

## Usuarios de prueba (ficticios)

Se crean solos la primera vez que arranca `usuarios-service`. Clave de todos: `Demo1234`.

| Correo | Rol |
|---|---|
| `admin@tiotec.cl` | ADMINISTRADOR |
| `supervisor@tiotec.cl` | SUPERVISOR |
| `tecnico@tiotec.cl` | TECNICO |
| `usuario@tiotec.cl` | USUARIO |

## Limitación conocida

El servicio identifica a quien llama con la cabecera `X-Usuario-Id` (el id que entrega el login), sin tokens firmados. Es una simplificación académica: sirve para demostrar permisos por rol, no para producción.
