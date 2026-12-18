package pe.intevex.library.infrastructure.web;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pe.intevex.library.domain.exception.*;

import java.net.URI;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler({BookNotFoundException.class, MemberNotFoundException.class, LoanNotFoundException.class})
    public ProblemDetail handleNotFound(RuntimeException ex, HttpServletRequest request) {
        return problem(HttpStatus.NOT_FOUND, "Recurso no encontrado", ex.getMessage(), request);
    }

    @ExceptionHandler(DuplicateIsbnException.class)
    public ProblemDetail handleDuplicate(DuplicateIsbnException ex, HttpServletRequest request) {
        return problem(HttpStatus.CONFLICT, "Libro duplicado", ex.getMessage(), request);
    }

    @ExceptionHandler({InvalidLoanStateException.class, BookHasActiveLoansException.class})
    public ProblemDetail handleState(RuntimeException ex, HttpServletRequest request) {
        return problem(HttpStatus.CONFLICT, "Operación no permitida", ex.getMessage(), request);
    }

    @ExceptionHandler(NoCopiesAvailableException.class)
    public ProblemDetail handleNoCopies(NoCopiesAvailableException ex, HttpServletRequest request) {
        ProblemDetail result = problem(HttpStatus.CONFLICT, "Sin copias disponibles", ex.getMessage(), request);
        result.setProperty("isbn", ex.getIsbn());
        return result;
    }

    @ExceptionHandler(LoanLimitExceededException.class)
    public ProblemDetail handleLimit(LoanLimitExceededException ex, HttpServletRequest request) {
        ProblemDetail result = problem(HttpStatus.CONFLICT, "Límite de préstamos", ex.getMessage(), request);
        result.setProperty("maxLoans", ex.getMaxLoans());
        return result;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleBadRequest(IllegalArgumentException ex, HttpServletRequest request) {
        return problem(HttpStatus.BAD_REQUEST, "Datos inválidos", ex.getMessage(), request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        var errors = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> Map.of("field", error.getField(), "message", String.valueOf(error.getDefaultMessage())))
                .toList();
        ProblemDetail result = problem(HttpStatus.BAD_REQUEST, "Datos inválidos",
                "La petición tiene " + errors.size() + " error(es)", request);
        result.setProperty("errors", errors);
        return result;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleUnreadable(HttpMessageNotReadableException ex, HttpServletRequest request) {
        return problem(HttpStatus.BAD_REQUEST, "Cuerpo de la petición inválido",
                "El JSON enviado no se puede leer", request);
    }

    private ProblemDetail problem(HttpStatus status, String title, String detail, HttpServletRequest request) {
        ProblemDetail result = ProblemDetail.forStatusAndDetail(status, detail);
        result.setTitle(title);
        result.setInstance(URI.create(request.getRequestURI()));
        return result;
    }
}
