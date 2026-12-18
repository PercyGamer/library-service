package pe.intevex.library.domain.exception;

public class BookNotFoundException extends RuntimeException {
    public BookNotFoundException(String isbn) {
        super("No existe un libro con ISBN " + isbn);
    }
}
