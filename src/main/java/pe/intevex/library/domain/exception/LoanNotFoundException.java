package pe.intevex.library.domain.exception;

public class LoanNotFoundException extends RuntimeException {
    public LoanNotFoundException(String id) {
        super("No existe un préstamo con id " + id);
    }
}
