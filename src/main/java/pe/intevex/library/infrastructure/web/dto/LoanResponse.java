package pe.intevex.library.infrastructure.web.dto;

import pe.intevex.library.domain.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public record LoanResponse(String id, String memberId, String memberName, String isbn, String title,
                           LocalDate loanDate, LocalDate dueDate, LoanStatus status, LocalDate returnDate,
                           BigDecimal fine) {
    public static LoanResponse from(Loan loan) {
        return new LoanResponse(loan.getId(), loan.getMember().id(), loan.getMember().fullName(),
                loan.getBook().getIsbn(), loan.getBook().getTitle(), loan.getLoanDate(),
                loan.getDueDate(), loan.getStatus(), loan.getReturnDate(), loan.getFine());
    }
}
