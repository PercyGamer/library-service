package pe.intevex.library.application;

import org.springframework.stereotype.Service;
import pe.intevex.library.application.port.BookRepository;
import pe.intevex.library.domain.Book;
import pe.intevex.library.domain.exception.*;

import java.util.List;

@Service
public class BookService {
    private final BookRepository books;

    public BookService(BookRepository books) {
        this.books = books;
    }

    public List<Book> findAll() {
        return books.findAll();
    }

    public Book getByIsbn(String isbn) {
        return books.findByIsbn(isbn).orElseThrow(() -> new BookNotFoundException(isbn));
    }

    public Book create(String isbn, String title, String author, int copies) {
        synchronized (books) {
            if (books.existsByIsbn(isbn)) {
                throw new DuplicateIsbnException(isbn);
            }
            Book book = new Book(isbn, title, author, copies);
            books.save(book);
            return book;
        }
    }

    public Book update(String isbn, String title, String author, int copies) {
        synchronized (books) {
            Book book = getByIsbn(isbn);
            book.changeDetails(title, author, copies);
            books.save(book);
            return book;
        }
    }

    public void delete(String isbn) {
        synchronized (books) {
            Book book = getByIsbn(isbn);
            if (book.getBorrowedCopies() > 0) {
                throw new BookHasActiveLoansException(isbn, book.getBorrowedCopies());
            }
            books.deleteByIsbn(isbn);
        }
    }
}
