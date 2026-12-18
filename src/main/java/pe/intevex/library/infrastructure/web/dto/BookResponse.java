package pe.intevex.library.infrastructure.web.dto;

import pe.intevex.library.domain.*;

public record BookResponse(String isbn, String title, String author, int totalCopies, int availableCopies) {
    public static BookResponse from(Book book) {
        return new BookResponse(book.getIsbn(), book.getTitle(), book.getAuthor(),
                book.getTotalCopies(), book.availableCopies());
    }
}
