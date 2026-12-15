package cl.duoc.tiotec.usuarios.config;

import java.time.Clock;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import cl.duoc.tiotec.usuarios.model.Rol;
import cl.duoc.tiotec.usuarios.model.Usuario;
import cl.duoc.tiotec.usuarios.repository.UsuarioRepository;

// #usuarios de prueba: uno por rol, solo si la tabla esta vacia
/** Datos ficticios para demostrar los 4 roles. Clave de todos: Demo1234 (ver README). */
@Component
@ConditionalOnProperty(name = "tiotec.semilla.activa", havingValue = "true")
public class UsuariosDePrueba implements ApplicationRunner {

    private final UsuarioRepository repositorio;
    private final PasswordEncoder codificador;
    private final Clock reloj;

    public UsuariosDePrueba(UsuarioRepository repositorio, PasswordEncoder codificador, Clock reloj) {
        this.repositorio = repositorio;
        this.codificador = codificador;
        this.reloj = reloj;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (repositorio.count() > 0) {
            return;
        }
        crear("Admin TioTec", "admin@tiotec.cl", Rol.ADMINISTRADOR);
        crear("Supervisora Sofia", "supervisor@tiotec.cl", Rol.SUPERVISOR);
        crear("Tecnico Tomas", "tecnico@tiotec.cl", Rol.TECNICO);
        crear("Usuario Ursula", "usuario@tiotec.cl", Rol.USUARIO);
    }

    private void crear(String nombre, String correo, Rol rol) {
        repositorio.save(new Usuario(nombre, correo, codificador.encode("Demo1234"), rol, reloj.millis()));
    }
}
