package cl.duoc.cacique.exception;

/** Se lanza cuando una operación viola una regla de negocio (R1, R2, R3, identificador duplicado). */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
