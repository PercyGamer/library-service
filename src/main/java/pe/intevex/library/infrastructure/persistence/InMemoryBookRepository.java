package pe.intevex.library.infrastructure.persistence;

import org.springframework.stereotype.Repository;
import pe.intevex.library.application.port.BookRepository;
import pe.intevex.library.domain.Book;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryBookRepository implements BookRepository {
    private final Map<String, Book> books = new ConcurrentHashMap<>();

    public InMemoryBookRepository() {
        save(new Book("978-0134685991", "Effective Java", "Joshua Bloch", 3));
        save(new Book("978-0132350884", "Clean Code", "Robert C. Martin", 2));
        save(new Book("978-1617294945", "Spring in Action", "Craig Walls", 1));
        save(new Book("978-0596009205", "Head First Java", "Kathy Sierra", 4));
    }

    @Override
    public List<Book> findAll() {
        return books.values().stream().sorted(Comparator.comparing(Book::getTitle)).toList();
    }

    @Override
    public Optional<Book> findByIsbn(String isbn) {
        return Optional.ofNullable(books.get(isbn));
    }

    @Override
    public void save(Book book) {
        books.put(book.getIsbn(), book);
    }

    @Override
    public boolean existsByIsbn(String isbn) {
        return books.containsKey(isbn);
    }

    @Override
    public void deleteByIsbn(String isbn) {
        books.remove(isbn);
    }
}
