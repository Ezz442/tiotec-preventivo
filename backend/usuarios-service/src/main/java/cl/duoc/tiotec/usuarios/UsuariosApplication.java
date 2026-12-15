package cl.duoc.tiotec.usuarios;

import java.time.Clock;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

// #inicio del microservicio usuarios (puerto 8083)
@SpringBootApplication
public class UsuariosApplication {

    public static void main(String[] args) {
        SpringApplication.run(UsuariosApplication.class, args);
    }

    /** Reloj inyectable: permite fijar la hora en las pruebas. */
    @Bean
    public Clock reloj() {
        return Clock.systemUTC();
    }

    /** BCrypt: las contrasenas nunca se guardan en texto plano. */
    @Bean
    public PasswordEncoder codificador() {
        return new BCryptPasswordEncoder();
    }
}
