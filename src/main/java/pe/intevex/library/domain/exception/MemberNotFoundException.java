package pe.intevex.library.domain.exception;

public class MemberNotFoundException extends RuntimeException {
    public MemberNotFoundException(String id) {
        super("No existe un socio con id " + id);
    }
}
