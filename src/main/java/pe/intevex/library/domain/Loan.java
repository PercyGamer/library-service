package pe.intevex.library.domain;

import pe.intevex.library.domain.exception.InvalidLoanStateException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import java.util.UUID;

public class Loan {
    private final String id = UUID.randomUUID().toString().substring(0, 8);
    private final Member member;
    private final Book book;
    private final LocalDate loanDate;
    private final LocalDate dueDate;
    private LoanStatus status = LoanStatus.ACTIVE;
    private LocalDate returnDate;
    private BigDecimal fine = BigDecimal.ZERO.setScale(2);

    public Loan(Member member, Book book, LocalDate loanDate) {
        this.member = Objects.requireNonNull(member, "El socio es obligatorio");
        this.book = Objects.requireNonNull(book, "El libro es obligatorio");
        this.loanDate = Objects.requireNonNull(loanDate, "La fecha es obligatoria");
        this.dueDate = loanDate.plusDays(member.type().getLoanDays());
        book.lendCopy();
    }

    public boolean isOverdue(LocalDate today) {
        return status == LoanStatus.ACTIVE && today.isAfter(dueDate);
    }

    public void returnBook(LocalDate today, BigDecimal finePerDay) {
        if (!status.canTransitionTo(LoanStatus.RETURNED)) {
            throw new InvalidLoanStateException("El préstamo " + id + " ya fue devuelto");
        }
        long daysLate = Math.max(0, ChronoUnit.DAYS.between(dueDate, today));
        fine = finePerDay.multiply(BigDecimal.valueOf(daysLate)).setScale(2, RoundingMode.HALF_UP);
        returnDate = today;
        status = LoanStatus.RETURNED;
        book.receiveCopy();
    }

    public String getId() { return id; }
    public Member getMember() { return member; }
    public Book getBook() { return book; }
    public LocalDate getLoanDate() { return loanDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LoanStatus getStatus() { return status; }
    public LocalDate getReturnDate() { return returnDate; }
    public BigDecimal getFine() { return fine; }
}
