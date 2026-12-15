package cl.duoc.tiotec.usuarios.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// #tabla usuario en la base de datos
/** Cuenta de la app. La contrasena y el codigo de recuperacion se guardan solo con hash BCrypt. */
@Entity
@Table(name = "usuario")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 40)
    private String nombre;

    @Column(nullable = false, unique = true, length = 80)
    private String correo;

    @Column(nullable = false, length = 100)
    private String contrasenaHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Rol rol;

    @Column(nullable = false)
    private boolean activo = true;

    @Column(length = 100)
    private String codigoRecuperacionHash;

    private Long codigoExpiraEn;

    @Column(nullable = false)
    private long creadoEn;

    @Column(nullable = false)
    private long actualizadoEn;

    protected Usuario() {
        // requerido por JPA
    }

    public Usuario(String nombre, String correo, String contrasenaHash, Rol rol, long ahora) {
        this.nombre = nombre;
        this.correo = correo;
        this.contrasenaHash = contrasenaHash;
        this.rol = rol;
        this.creadoEn = ahora;
        this.actualizadoEn = ahora;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getCorreo() { return correo; }
    public String getContrasenaHash() { return contrasenaHash; }
    public Rol getRol() { return rol; }
    public boolean isActivo() { return activo; }
    public String getCodigoRecuperacionHash() { return codigoRecuperacionHash; }
    public Long getCodigoExpiraEn() { return codigoExpiraEn; }
    public long getCreadoEn() { return creadoEn; }
    public long getActualizadoEn() { return actualizadoEn; }

    public void actualizarPerfil(String nombre, String correo, long ahora) {
        this.nombre = nombre;
        this.correo = correo;
        this.actualizadoEn = ahora;
    }

    public void cambiarRolYEstado(Rol rol, boolean activo, long ahora) {
        this.rol = rol;
        this.activo = activo;
        this.actualizadoEn = ahora;
    }

    public void cambiarContrasena(String nuevoHash, long ahora) {
        this.contrasenaHash = nuevoHash;
        this.codigoRecuperacionHash = null;
        this.codigoExpiraEn = null;
        this.actualizadoEn = ahora;
    }

    public void guardarCodigoRecuperacion(String hash, long expiraEn) {
        this.codigoRecuperacionHash = hash;
        this.codigoExpiraEn = expiraEn;
    }
}
