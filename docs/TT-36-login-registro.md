# TT-36 · Login y registro · TT-42 · URLs por entorno

## TT-42 · URLs por entorno

Las direcciones de los tres microservicios ya no están escritas en `ConfigRed.kt`. Salen de `BuildConfig`, que se genera en `app/build.gradle.kts`:

- Por defecto usan `10.0.2.2` (el emulador ve el computador con esa IP), así que **no hace falta `adb reverse`**.
- Para un teléfono físico o el computador del laboratorio se agrega en `local.properties` (no se sube a GitHub): `tiotec.host=192.168.1.50`.
- Puertos: solicitudes `8081`, dispositivos `8082`, usuarios `8083`.

Pruebas: `ConfigRedTest` (formato de las URLs, puertos y host común) y `ServiciosRemotosTest`.

## TT-36 · Login y registro

**Flujo:** al abrir la app, `MainActivity` observa la sesión (`SesionViewModel`). Sin sesión muestra `AutenticacionRuta` (login ⇄ registro, con transición animada); con sesión muestra la app y en *Perfil* la cuenta y el botón *Cerrar sesión*.

| Capa | Archivos |
|---|---|
| Domain | `Sesion.kt` (`Sesion`, `RolUsuario`, `Permiso`), `ValidadorFormularios.validarLogin / validarRegistro` |
| Data remota | `UsuariosApi`, `UsuariosModelos` (DTOs), `MapeadoresUsuarios` (DTO → `Sesion`) |
| Persistencia | `SesionDataStore`, `SesionRepository` (guarda id, nombre, correo, rol y permisos; **nunca la contraseña**) |
| Repository | `AuthRepository` (login y registro contra `usuarios-service`; errores como `ErrorRemoto`) |
| ViewModel | `LoginViewModel`, `RegistroViewModel`, `SesionViewModel` + `AuthUiState` |
| UI | `LoginScreen`, `RegistroScreen`, `AutenticacionRuta`, `CamposAuth` (campo con error y campo de contraseña con *Mostrar/Ocultar*) |

**Validaciones** (las mismas que `usuarios-service`): nombre 2 a 40 caracteres; correo con formato válido (hasta 80); contraseña de 8 a 64 con letras y números; repetir igual a la contraseña. Los errores aparecen por campo con ícono y mensaje. Los errores del servicio (credenciales incorrectas, correo repetido, sin conexión) aparecen bajo el botón.

**Por qué la validación está fuera de la UI:** `ValidadorFormularios` no depende de Android; los ViewModels copian sus errores al `UiState` y la pantalla solo los dibuja.

**Pruebas:** `ValidadorAuthTest`, `AuthRepositoryTest`, `LoginViewModelTest`, `RegistroViewModelTest`, `SesionViewModelTest` (con un `usuarios-service` y un almacén de sesión falsos, sin red ni Android).

**Nota:** el perfil ficticio local (alias y nivel de experiencia) sigue existiendo y es independiente de la cuenta. TT-37 agrega editar el perfil de la cuenta y recuperar la contraseña; TT-38 usa el rol para decidir qué pantallas ve cada usuario.
