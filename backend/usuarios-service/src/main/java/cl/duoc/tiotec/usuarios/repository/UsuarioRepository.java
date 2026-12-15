package cl.duoc.tiotec.usuarios.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import cl.duoc.tiotec.usuarios.model.Rol;
import cl.duoc.tiotec.usuarios.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByCorreo(String correo);

    boolean existsByCorreo(String correo);

    boolean existsByCorreoAndIdNot(String correo, Long id);

    List<Usuario> findByRolOrderByNombreAsc(Rol rol);

    List<Usuario> findAllByOrderByNombreAsc();

    long countByRolAndActivoTrue(Rol rol);
}
