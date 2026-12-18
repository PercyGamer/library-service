package pe.intevex.library.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateLoanRequest(
        @NotBlank(message = "es obligatorio") String memberId,
        @NotBlank(message = "es obligatorio") String isbn) {
}
