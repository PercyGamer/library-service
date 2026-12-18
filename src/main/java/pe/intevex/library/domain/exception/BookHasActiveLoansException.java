package pe.intevex.library.domain.exception;

public class BookHasActiveLoansException extends RuntimeException {
    public BookHasActiveLoansException(String isbn, int borrowedCopies) {
        super("No se puede eliminar el libro " + isbn + ": tiene " + borrowedCopies + " copia(s) prestada(s)");
    }
}
