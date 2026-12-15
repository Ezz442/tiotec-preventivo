package cl.duoc.tiotec.usuarios.service;

import java.security.SecureRandom;
import java.time.Clock;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.duoc.tiotec.usuarios.dto.CambioContrasenaRequest;
import cl.duoc.tiotec.usuarios.dto.LoginRequest;
import cl.duoc.tiotec.usuarios.dto.PerfilRequest;
import cl.duoc.tiotec.usuarios.dto.RecuperacionConfirmacionRequest;
import cl.duoc.tiotec.usuarios.dto.RecuperacionRequest;
import cl.duoc.tiotec.usuarios.dto.RecuperacionResponse;
import cl.duoc.tiotec.usuarios.dto.RegistroRequest;
import cl.duoc.tiotec.usuarios.dto.UsuarioAdminRequest;
import cl.duoc.tiotec.usuarios.dto.UsuarioResponse;
import cl.duoc.tiotec.usuarios.exception.AccesoDenegadoException;
import cl.duoc.tiotec.usuarios.exception.NoAutenticadoException;
import cl.duoc.tiotec.usuarios.exception.RecursoNoEncontradoException;
import cl.duoc.tiotec.usuarios.exception.ReglaNegocioException;
import cl.duoc.tiotec.usuarios.model.Permiso;
import cl.duoc.tiotec.usuarios.model.Rol;
import cl.duoc.tiotec.usuarios.model.Usuario;
import cl.duoc.tiotec.usuarios.repository.UsuarioRepository;

// #reglas de negocio de usuarios, login, recuperacion y roles
@Service
@Transactional
public class UsuarioService {

    private static final String MSG_CREDENCIALES = "Correo o contrasena incorrectos.";
    private static final String MSG_RECUPERACION =
            "Si el correo esta registrado, se genero un codigo de recuperacion.";

    private final UsuarioRepository repositorio;
    private final PasswordEncoder codificador;
    private final Clock reloj;
    private final long minutosCodigo;
    private final SecureRandom azar = new SecureRandom();

    public UsuarioService(UsuarioRepository repositorio, PasswordEncoder codificador, Clock reloj,
                          @Value("${tiotec.recuperacion.minutos:10}") long minutosCodigo) {
        this.repositorio = repositorio;
        this.codificador = codificador;
        this.reloj = reloj;
        this.minutosCodigo = minutosCodigo;
    }

    // ---------- Registro, login y recuperacion (publicos) ----------

    /** Registro publico: siempre rol USUARIO, nadie puede elegir su propio rol. */
    public UsuarioResponse registrar(RegistroRequest datos) {
        exigirCorreoLibre(datos.correo(), null);
        Usuario nuevo = new Usuario(datos.nombre(), datos.correo(),
                codificador.encode(datos.contrasena()), Rol.USUARIO, reloj.millis());
        return UsuarioResponse.de(repositorio.save(nuevo));
    }

    @Transactional(readOnly = true)
    public UsuarioResponse login(LoginRequest datos) {
        Usuario u = repositorio.findByCorreo(datos.correo())
                .filter(x -> codificador.matches(datos.contrasena(), x.getContrasenaHash()))
                .orElseThrow(() -> new NoAutenticadoException(MSG_CREDENCIALES));
        if (!u.isActivo()) {
            throw new AccesoDenegadoException("Tu cuenta esta desactivada. Contacta al administrador.");
        }
        return UsuarioResponse.de(u);
    }

    /** Genera un codigo de 6 digitos con vigencia limitada. No revela si el correo existe. */
    public RecuperacionResponse solicitarRecuperacion(RecuperacionRequest datos) {
        return repositorio.findByCorreo(datos.correo())
                .filter(Usuario::isActivo)
                .map(u -> {
                    String codigo = String.format("%06d", azar.nextInt(1_000_000));
                    u.guardarCodigoRecuperacion(codificador.encode(codigo),
                            reloj.millis() + minutosCodigo * 60_000L);
                    return new RecuperacionResponse(MSG_RECUPERACION, codigo);
                })
                .orElse(new RecuperacionResponse(MSG_RECUPERACION, null));
    }

    public void confirmarRecuperacion(RecuperacionConfirmacionRequest datos) {
        Usuario u = repositorio.findByCorreo(datos.correo())
                .orElseThrow(() -> new ReglaNegocioException("Codigo invalido o vencido."));
        boolean valido = u.getCodigoRecuperacionHash() != null
                && u.getCodigoExpiraEn() != null
                && u.getCodigoExpiraEn() >= reloj.millis()
                && codificador.matches(datos.codigo(), u.getCodigoRecuperacionHash());
        if (!valido) {
            throw new ReglaNegocioException("Codigo invalido o vencido.");
        }
        u.cambiarContrasena(codificador.encode(datos.nueva()), reloj.millis());
    }

    // ---------- Perfil (el propio usuario o un administrador) ----------

    @Transactional(readOnly = true)
    public UsuarioResponse obtener(Long actorId, Long id) {
        exigirPropioOAdmin(actorId, id);
        return UsuarioResponse.de(buscar(id));
    }

    public UsuarioResponse actualizarPerfil(Long actorId, Long id, PerfilRequest datos) {
        exigirPropioOAdmin(actorId, id);
        Usuario u = buscar(id);
        exigirCorreoLibre(datos.correo(), id);
        u.actualizarPerfil(datos.nombre(), datos.correo(), reloj.millis());
        return UsuarioResponse.de(u);
    }

    /** Solo el dueno de la cuenta cambia su contrasena (pide la actual). */
    public void cambiarContrasena(Long actorId, Long id, CambioContrasenaRequest datos) {
        Usuario actor = exigirActor(actorId);
        if (!actor.getId().equals(id)) {
            throw new AccesoDenegadoException("Solo puedes cambiar tu propia contrasena.");
        }
        if (!codificador.matches(datos.actual(), actor.getContrasenaHash())) {
            throw new ReglaNegocioException("La contrasena actual no es correcta.");
        }
        actor.cambiarContrasena(codificador.encode(datos.nueva()), reloj.millis());
    }

    // ---------- Gestion de usuarios (permiso GESTIONAR_USUARIOS) ----------

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar(Long actorId, Rol rol) {
        exigirPermiso(actorId, Permiso.GESTIONAR_USUARIOS);
        List<Usuario> lista = rol == null
                ? repositorio.findAllByOrderByNombreAsc()
                : repositorio.findByRolOrderByNombreAsc(rol);
        return lista.stream().map(UsuarioResponse::de).toList();
    }

    public UsuarioResponse crear(Long actorId, UsuarioAdminRequest datos) {
        exigirPermiso(actorId, Permiso.GESTIONAR_USUARIOS);
        if (datos.contrasena() == null || datos.contrasena().isBlank()) {
            throw new ReglaNegocioException("La contrasena es obligatoria al crear un usuario.");
        }
        exigirCorreoLibre(datos.correo(), null);
        Usuario nuevo = new Usuario(datos.nombre(), datos.correo(),
                codificador.encode(datos.contrasena()), datos.rol(), reloj.millis());
        if (Boolean.FALSE.equals(datos.activo())) {
            nuevo.cambiarRolYEstado(datos.rol(), false, reloj.millis());
        }
        return UsuarioResponse.de(repositorio.save(nuevo));
    }

    public UsuarioResponse actualizar(Long actorId, Long id, UsuarioAdminRequest datos) {
        exigirPermiso(actorId, Permiso.GESTIONAR_USUARIOS);
        Usuario u = buscar(id);
        exigirCorreoLibre(datos.correo(), id);
        boolean activo = datos.activo() == null || datos.activo();
        boolean dejaDeSerAdminActivo = u.getRol() == Rol.ADMINISTRADOR && u.isActivo()
                && (datos.rol() != Rol.ADMINISTRADOR || !activo);
        if (dejaDeSerAdminActivo) {
            exigirOtroAdministrador();
        }
        u.actualizarPerfil(datos.nombre(), datos.correo(), reloj.millis());
        u.cambiarRolYEstado(datos.rol(), activo, reloj.millis());
        return UsuarioResponse.de(u);
    }

    public void eliminar(Long actorId, Long id) {
        exigirPermiso(actorId, Permiso.GESTIONAR_USUARIOS);
        Usuario u = buscar(id);
        if (u.getId().equals(actorId)) {
            throw new ReglaNegocioException("No puedes eliminar tu propia cuenta.");
        }
        if (u.getRol() == Rol.ADMINISTRADOR && u.isActivo()) {
            exigirOtroAdministrador();
        }
        repositorio.delete(u);
    }

    // ---------- Apoyo ----------

    private Usuario buscar(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario " + id + "."));
    }

    private Usuario exigirActor(Long actorId) {
        if (actorId == null) {
            throw new NoAutenticadoException("Falta identificar al usuario (cabecera X-Usuario-Id).");
        }
        return repositorio.findById(actorId)
                .filter(Usuario::isActivo)
                .orElseThrow(() -> new NoAutenticadoException("Usuario no valido o desactivado."));
    }

    private void exigirPermiso(Long actorId, Permiso permiso) {
        Usuario actor = exigirActor(actorId);
        if (!actor.getRol().tiene(permiso)) {
            throw new AccesoDenegadoException("Tu rol no tiene permiso para esta accion.");
        }
    }

    private void exigirPropioOAdmin(Long actorId, Long id) {
        Usuario actor = exigirActor(actorId);
        if (!actor.getId().equals(id) && !actor.getRol().tiene(Permiso.GESTIONAR_USUARIOS)) {
            throw new AccesoDenegadoException("Solo puedes ver o editar tu propio perfil.");
        }
    }

    private void exigirCorreoLibre(String correo, Long idPropio) {
        boolean ocupado = idPropio == null
                ? repositorio.existsByCorreo(correo)
                : repositorio.existsByCorreoAndIdNot(correo, idPropio);
        if (ocupado) {
            throw new ReglaNegocioException("Ya existe una cuenta con ese correo.");
        }
    }

    private void exigirOtroAdministrador() {
        if (repositorio.countByRolAndActivoTrue(Rol.ADMINISTRADOR) <= 1) {
            throw new ReglaNegocioException("Debe quedar al menos un administrador activo.");
        }
    }
}
