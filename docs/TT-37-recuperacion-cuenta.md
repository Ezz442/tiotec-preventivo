# TT-37 · Recuperar contraseña y editar la cuenta

Cubre los mínimos de la EFT: **recuperar contraseña** y **editar perfil** (la cuenta con la que se inicia sesión).
Todo se hace contra `usuarios-service` (puerto 8083); la app solo valida los campos y muestra la respuesta.

## Recuperar contraseña (sin sesión)

1. En el login, **¿Olvidaste tu contraseña?**.
2. Se escribe el correo y **Pedir código**. El servicio responde igual exista o no la cuenta (no revela si el correo está registrado).
3. Como el proyecto **no envía correos**, el código de 6 dígitos aparece en pantalla como *código de demostración* (campo `codigoDemo` de la respuesta). En un sistema real llegaría por correo. Vale 10 minutos.
4. Se escribe el código y la contraseña nueva dos veces → **Cambiar contraseña**. No se abre sesión: se vuelve al login y se entra con la clave nueva.

| Paso | Endpoint |
|---|---|
| Pedir código | `POST /api/usuarios/recuperacion` `{correo}` |
| Confirmar | `POST /api/usuarios/recuperacion/confirmar` `{correo, codigo, nueva}` |

## Mi cuenta (con sesión)

Perfil → **Mi cuenta**:

- **Tus datos de acceso**: nombre (2 a 40 caracteres) y correo. Al guardar, la sesión guardada se actualiza y Perfil muestra el nombre nuevo.
- **Cambiar contraseña**: contraseña actual, nueva y repetirla. La nueva debe ser distinta de la actual.

| Acción | Endpoint |
|---|---|
| Editar nombre y correo | `PUT /api/usuarios/{id}/perfil` (cabecera `X-Usuario-Id`) |
| Cambiar contraseña | `PATCH /api/usuarios/{id}/contrasena` (cabecera `X-Usuario-Id`) |

## Validaciones (en `ValidadorFormularios`, sin Android)

- Correo con formato válido, hasta 80 caracteres, sin espacios (se guarda en minúsculas).
- Código: exactamente 6 dígitos.
- Contraseña nueva: 8 a 64 caracteres con al menos una letra y un número.
- Repetir contraseña: igual a la nueva.
- El servicio vuelve a validar y sus mensajes (código vencido, correo repetido, contraseña actual incorrecta) se muestran tal cual.

## Cómo probarlo

1. Con `usuarios-service` encendido, en el login toca **¿Olvidaste tu contraseña?** con `usuario@tiotec.cl`.
2. Copia el código de demostración, escribe una clave nueva (por ejemplo `Nueva1234`) y vuelve al login: entra con ella.
3. Ya con sesión: Perfil → **Mi cuenta** → cambia el nombre → Perfil muestra el nombre nuevo.
4. Cambia la contraseña con la actual equivocada: debe mostrar *"La contrasena actual no es correcta."*.

> Para volver a la clave de demostración (`Demo1234`) se puede repetir la recuperación o reiniciar el servicio con el perfil `h2`, que recrea los usuarios de prueba.

## Pruebas

`ValidadorCuentaTest`, `AuthRepositoryCuentaTest`, `RecuperacionViewModelTest`, `CuentaViewModelTest` (JVM, con un `UsuariosApiFalsa`).
