package pe.intevex.library.domain;

import org.junit.jupiter.api.Test;
import pe.intevex.library.domain.exception.InvalidLoanStateException;
import pe.intevex.library.domain.exception.NoCopiesAvailableException;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.*;

class LoanTest {
    private final Member ana = new Member("M-1", "Ana Torres", MemberType.STUDENT);
    private final LocalDate start = LocalDate.of(2026, 12, 1);
    private final BigDecimal rate = new BigDecimal("1.50");
    private final Book book = new Book("978-0134685991", "Effective Java", "Joshua Bloch", 3);

    @Test
    void unEstudianteTiene14Dias() {
        Loan loan = new Loan(ana, book, start);
        assertThat(loan.getDueDate()).isEqualTo("2026-12-15");
        assertThat(book.availableCopies()).isEqualTo(2);
    }

    @Test
    void cobraMultaPorCadaDiaDeRetraso() {
        Loan loan = new Loan(ana, book, start);
        loan.returnBook(start.withDayOfMonth(18), rate);
        assertThat(loan.getFine()).isEqualByComparingTo("4.50");
        assertThat(loan.getStatus()).isEqualTo(LoanStatus.RETURNED);
        assertThat(book.availableCopies()).isEqualTo(3);
    }

    @Test
    void noCobraMultaSiDevuelveATiempo() {
        Loan loan = new Loan(ana, book, start);
        loan.returnBook(start.withDayOfMonth(10), rate);
        assertThat(loan.getFine()).isEqualByComparingTo("0.00");
    }

    @Test
    void noSePuedeDevolverDosVeces() {
        Loan loan = new Loan(ana, book, start);
        loan.returnBook(start, rate);
        assertThatThrownBy(() -> loan.returnBook(start, rate)).isInstanceOf(InvalidLoanStateException.class);
    }

    @Test
    void noPrestaSiNoQuedanCopias() {
        Book last = new Book("978-1617294945", "Spring in Action", "Craig Walls", 1);
        new Loan(ana, last, start);
        assertThatThrownBy(() -> new Loan(ana, last, start)).isInstanceOf(NoCopiesAvailableException.class);
    }

    @Test
    void estaVencidoSiPasoLaFechaLimite() {
        Loan loan = new Loan(ana, book, start);
        assertThat(loan.isOverdue(start.plusDays(14))).isFalse();
        assertThat(loan.isOverdue(start.plusDays(15))).isTrue();
        loan.returnBook(start.plusDays(15), rate);
        assertThat(loan.isOverdue(start.plusDays(16))).isFalse();
    }
}
