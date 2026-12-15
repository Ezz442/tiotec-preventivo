package cl.duoc.tiotec.usuarios.exception;

/** Se traduce a HTTP 401: credenciales incorrectas o falta identificar a quien llama. */
public class NoAutenticadoException extends RuntimeException {

    public NoAutenticadoException(String mensaje) {
        super(mensaje);
    }
}
