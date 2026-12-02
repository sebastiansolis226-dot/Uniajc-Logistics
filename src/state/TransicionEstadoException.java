package state;

public class TransicionEstadoException extends RuntimeException {

    public TransicionEstadoException(String mensaje) {
        super(mensaje);
    }
}