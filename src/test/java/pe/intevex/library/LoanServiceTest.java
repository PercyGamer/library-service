package pe.intevex.library;

import pe.intevex.library.application.LoanService;

import org.junit.jupiter.api.Test;
import pe.intevex.library.infrastructure.persistence.InMemoryBookRepository;
import pe.intevex.library.infrastructure.persistence.InMemoryLoanRepository;
import pe.intevex.library.infrastructure.persistence.InMemoryMemberRepository;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

class LoanServiceTest {
    private final InMemoryLoanRepository loans = new InMemoryLoanRepository();
    private final InMemoryMemberRepository members = new InMemoryMemberRepository();
    private final InMemoryBookRepository books = new InMemoryBookRepository();

    private LoanService serviceAt(String instant) {
        Clock clock = Clock.fixed(Instant.parse(instant), ZoneOffset.UTC);
        return new LoanService(loans, members, books, clock, new BigDecimal("1.50"));
    }

    @Test
    void cobraTresDiasDeRetrasoConRelojFijo() {
        var first = serviceAt("2026-12-01T12:00:00Z");
        var loan = first.create("M-1", "978-0134685991");
        assertThat(first.findOverdue()).isEmpty();

        var eighteenth = serviceAt("2026-12-18T12:00:00Z");
        assertThat(eighteenth.findOverdue()).containsExactly(loan);
        assertThat(eighteenth.returnLoan(loan.getId()).getFine()).isEqualTo(new BigDecimal("4.50"));
        assertThat(eighteenth.findOverdue()).isEmpty();
    }
}
