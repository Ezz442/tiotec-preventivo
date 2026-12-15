package cl.duoc.tiotec.usuarios.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import cl.duoc.tiotec.usuarios.dto.CambioContrasenaRequest;
import cl.duoc.tiotec.usuarios.dto.LoginRequest;
import cl.duoc.tiotec.usuarios.dto.PerfilRequest;
import cl.duoc.tiotec.usuarios.dto.RecuperacionConfirmacionRequest;
import cl.duoc.tiotec.usuarios.dto.RecuperacionRequest;
import cl.duoc.tiotec.usuarios.dto.RecuperacionResponse;
import cl.duoc.tiotec.usuarios.dto.RegistroRequest;
import cl.duoc.tiotec.usuarios.dto.UsuarioAdminRequest;
import cl.duoc.tiotec.usuarios.dto.UsuarioResponse;
import cl.duoc.tiotec.usuarios.model.Rol;
import cl.duoc.tiotec.usuarios.service.UsuarioService;
import jakarta.validation.Valid;

// #controlador REST de usuarios
/**
 * Los endpoints de perfil y administracion identifican a quien llama con la cabecera `X-Usuario-Id`
 * (el id que devuelve el login). Es una simplificacion academica: no hay tokens firmados.
 */
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private static final String CABECERA = "X-Usuario-Id";

    private final UsuarioService servicio;

    public UsuarioController(UsuarioService servicio) {
        this.servicio = servicio;
    }

    // #endpoint registro (POST, publico)
    @PostMapping("/registro")
    public ResponseEntity<UsuarioResponse> registrar(@Valid @RequestBody RegistroRequest datos) {
        UsuarioResponse creado = servicio.registrar(datos);
        return ResponseEntity.created(URI.create("/api/usuarios/" + creado.id())).body(creado);
    }

    // #endpoint login (POST, publico)
    @PostMapping("/login")
    public UsuarioResponse login(@Valid @RequestBody LoginRequest datos) {
        return servicio.login(datos);
    }

    // #endpoint pedir codigo de recuperacion (POST, publico)
    @PostMapping("/recuperacion")
    public RecuperacionResponse solicitarRecuperacion(@Valid @RequestBody RecuperacionRequest datos) {
        return servicio.solicitarRecuperacion(datos);
    }

    // #endpoint confirmar recuperacion con codigo (POST, publico)
    @PostMapping("/recuperacion/confirmar")
    public ResponseEntity<Void> confirmarRecuperacion(@Valid @RequestBody RecuperacionConfirmacionRequest datos) {
        servicio.confirmarRecuperacion(datos);
        return ResponseEntity.noContent().build();
    }

    // #endpoint ver perfil (GET)
    @GetMapping("/{id}")
    public UsuarioResponse obtener(@RequestHeader(value = CABECERA, required = false) Long actor,
                                   @PathVariable Long id) {
        return servicio.obtener(actor, id);
    }

    // #endpoint editar perfil (PUT)
    @PutMapping("/{id}/perfil")
    public UsuarioResponse actualizarPerfil(@RequestHeader(value = CABECERA, required = false) Long actor,
                                            @PathVariable Long id, @Valid @RequestBody PerfilRequest datos) {
        return servicio.actualizarPerfil(actor, id, datos);
    }

    // #endpoint cambiar contrasena (PATCH)
    @PatchMapping("/{id}/contrasena")
    public ResponseEntity<Void> cambiarContrasena(@RequestHeader(value = CABECERA, required = false) Long actor,
                                                  @PathVariable Long id,
                                                  @Valid @RequestBody CambioContrasenaRequest datos) {
        servicio.cambiarContrasena(actor, id, datos);
        return ResponseEntity.noContent().build();
    }

    // #endpoint listar usuarios (GET, solo administrador)
    @GetMapping
    public List<UsuarioResponse> listar(@RequestHeader(value = CABECERA, required = false) Long actor,
                                        @RequestParam(required = false) Rol rol) {
        return servicio.listar(actor, rol);
    }

    // #endpoint crear usuario con rol (POST, solo administrador)
    @PostMapping
    public ResponseEntity<UsuarioResponse> crear(@RequestHeader(value = CABECERA, required = false) Long actor,
                                                 @Valid @RequestBody UsuarioAdminRequest datos) {
        UsuarioResponse creado = servicio.crear(actor, datos);
        return ResponseEntity.created(URI.create("/api/usuarios/" + creado.id())).body(creado);
    }

    // #endpoint editar usuario, rol y estado (PUT, solo administrador)
    @PutMapping("/{id}")
    public UsuarioResponse actualizar(@RequestHeader(value = CABECERA, required = false) Long actor,
                                      @PathVariable Long id, @Valid @RequestBody UsuarioAdminRequest datos) {
        return servicio.actualizar(actor, id, datos);
    }

    // #endpoint eliminar usuario (DELETE, solo administrador)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@RequestHeader(value = CABECERA, required = false) Long actor,
                                         @PathVariable Long id) {
        servicio.eliminar(actor, id);
        return ResponseEntity.noContent().build();
    }
}
