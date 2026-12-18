package pe.intevex.library.application.port;

import pe.intevex.library.domain.Loan;

import java.util.List;
import java.util.Optional;

public interface LoanRepository {
    List<Loan> findAll();
    Optional<Loan> findById(String id);
    void save(Loan loan);
}
