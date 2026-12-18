package pe.intevex.library.application;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import pe.intevex.library.application.port.*;
import pe.intevex.library.domain.*;
import pe.intevex.library.domain.exception.*;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
public class LoanService {
    private final LoanRepository loans;
    private final MemberRepository members;
    private final BookRepository books;
    private final Clock clock;
    private final BigDecimal finePerDay;

    public LoanService(LoanRepository loans, MemberRepository members, BookRepository books,
                       Clock clock, @Value("${library.fine-per-day}") BigDecimal finePerDay) {
        this.loans = loans;
        this.members = members;
        this.books = books;
        this.clock = clock;
        this.finePerDay = finePerDay;
    }

    public Loan create(String memberId, String isbn) {
        Member member = requireMember(memberId);
        // Compartimos el bloqueo con BookService para que validar y reservar sea una sola operación.
        synchronized (books) {
            Book book = books.findByIsbn(isbn).orElseThrow(() -> new BookNotFoundException(isbn));
            long active = loans.findAll().stream()
                    .filter(loan -> loan.getMember().id().equals(memberId))
                    .filter(loan -> loan.getStatus() == LoanStatus.ACTIVE)
                    .count();
            if (active >= member.type().getMaxLoans()) {
                throw new LoanLimitExceededException(member);
            }
            Loan loan = new Loan(member, book, LocalDate.now(clock));
            loans.save(loan);
            books.save(book);
            return loan;
        }
    }

    public Loan getById(String id) {
        return loans.findById(id).orElseThrow(() -> new LoanNotFoundException(id));
    }

    public Loan returnLoan(String id) {
        synchronized (books) {
            Loan loan = getById(id);
            loan.returnBook(LocalDate.now(clock), finePerDay);
            loans.save(loan);
            books.save(loan.getBook());
            return loan;
        }
    }

    public List<Loan> findByMember(String memberId) {
        requireMember(memberId);
        return loans.findAll().stream()
                .filter(loan -> loan.getMember().id().equals(memberId))
                .sorted(Comparator.comparing(Loan::getLoanDate))
                .toList();
    }

    public List<Loan> findOverdue() {
        LocalDate today = LocalDate.now(clock);
        return loans.findAll().stream().filter(loan -> loan.isOverdue(today)).toList();
    }

    private Member requireMember(String id) {
        return members.findById(id).orElseThrow(() -> new MemberNotFoundException(id));
    }
}
