package pe.intevex.library.infrastructure.web;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.intevex.library.application.LoanService;
import pe.intevex.library.infrastructure.web.dto.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/loans")
public class LoanController {
    private final LoanService loans;

    public LoanController(LoanService loans) {
        this.loans = loans;
    }

    @GetMapping("/overdue")
    public List<LoanResponse> findOverdue() {
        return loans.findOverdue().stream().map(LoanResponse::from).toList();
    }

    @GetMapping("/{id}")
    public LoanResponse findById(@PathVariable String id) {
        return LoanResponse.from(loans.getById(id));
    }

    @PostMapping
    public ResponseEntity<LoanResponse> create(@Valid @RequestBody CreateLoanRequest request) {
        LoanResponse body = LoanResponse.from(loans.create(request.memberId(), request.isbn()));
        return ResponseEntity.created(URI.create("/loans/" + body.id())).body(body);
    }

    @PostMapping("/{id}/return")
    public LoanResponse returnLoan(@PathVariable String id) {
        return LoanResponse.from(loans.returnLoan(id));
    }
}
