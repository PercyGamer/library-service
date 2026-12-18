package pe.intevex.library.domain;

import pe.intevex.library.domain.exception.NoCopiesAvailableException;

public class Book {
    private final String isbn;
    private String title;
    private String author;
    private int totalCopies;
    private int borrowedCopies;

    public Book(String isbn, String title, String author, int totalCopies) {
        if (isbn == null || isbn.isBlank()) {
            throw new IllegalArgumentException("El ISBN es obligatorio");
        }
        this.isbn = isbn;
        changeDetails(title, author, totalCopies);
    }

    public void changeDetails(String title, String author, int totalCopies) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("El título es obligatorio");
        }
        if (author == null || author.isBlank()) {
            throw new IllegalArgumentException("El autor es obligatorio");
        }
        if (totalCopies <= 0 || totalCopies < borrowedCopies) {
            throw new IllegalArgumentException("Las copias deben ser mayores que 0 y no menos que las prestadas ("
                    + borrowedCopies + ")");
        }
        this.title = title;
        this.author = author;
        this.totalCopies = totalCopies;
    }

    public void lendCopy() {
        if (availableCopies() == 0) {
            throw new NoCopiesAvailableException(this);
        }
        borrowedCopies++;
    }

    public void receiveCopy() {
        if (borrowedCopies > 0) {
            borrowedCopies--;
        }
    }

    public int availableCopies() {
        return totalCopies - borrowedCopies;
    }

    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public int getTotalCopies() { return totalCopies; }
    public int getBorrowedCopies() { return borrowedCopies; }
}
