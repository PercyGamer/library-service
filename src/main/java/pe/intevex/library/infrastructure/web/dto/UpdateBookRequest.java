package pe.intevex.library.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record UpdateBookRequest(
        @NotBlank(message = "es obligatorio") String title,
        @NotBlank(message = "es obligatorio") String author,
        @Positive(message = "debe ser mayor que 0") int copies) {
}
