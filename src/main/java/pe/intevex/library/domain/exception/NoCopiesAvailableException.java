package pe.intevex.library.domain.exception;

import pe.intevex.library.domain.Book;

public class NoCopiesAvailableException extends RuntimeException {
    private final String isbn;

    public NoCopiesAvailableException(Book book) {
        super("No hay copias disponibles de '" + book.getTitle() + "'");
        this.isbn = book.getIsbn();
    }

    public String getIsbn() { return isbn; }
}
