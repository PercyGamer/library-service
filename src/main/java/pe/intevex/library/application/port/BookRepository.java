package pe.intevex.library.application.port;

import pe.intevex.library.domain.Book;

import java.util.List;
import java.util.Optional;

public interface BookRepository {
    List<Book> findAll();
    Optional<Book> findByIsbn(String isbn);
    void save(Book book);
    boolean existsByIsbn(String isbn);
    void deleteByIsbn(String isbn);
}
