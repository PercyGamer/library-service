package pe.intevex.library.infrastructure.web;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.intevex.library.application.BookService;
import pe.intevex.library.infrastructure.web.dto.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/books")
public class BookController {
    private final BookService books;

    public BookController(BookService books) {
        this.books = books;
    }

    @GetMapping
    public List<BookResponse> findAll() {
        return books.findAll().stream().map(BookResponse::from).toList();
    }

    @GetMapping("/{isbn}")
    public BookResponse findByIsbn(@PathVariable String isbn) {
        return BookResponse.from(books.getByIsbn(isbn));
    }

    @PostMapping
    public ResponseEntity<BookResponse> create(@Valid @RequestBody CreateBookRequest request) {
        BookResponse body = BookResponse.from(books.create(request.isbn(), request.title(), request.author(), request.copies()));
        return ResponseEntity.created(URI.create("/books/" + body.isbn())).body(body);
    }

    @PutMapping("/{isbn}")
    public BookResponse update(@PathVariable String isbn, @Valid @RequestBody UpdateBookRequest request) {
        return BookResponse.from(books.update(isbn, request.title(), request.author(), request.copies()));
    }

    @DeleteMapping("/{isbn}")
    public ResponseEntity<Void> delete(@PathVariable String isbn) {
        books.delete(isbn);
        return ResponseEntity.noContent().build();
    }
}
