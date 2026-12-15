package cl.duoc.tiotec.usuarios.exception;

/** Se traduce a HTTP 403: el usuario existe pero su rol no permite la accion. */
public class AccesoDenegadoException extends RuntimeException {

    public AccesoDenegadoException(String mensaje) {
        super(mensaje);
    }
}
