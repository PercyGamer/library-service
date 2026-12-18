package pe.intevex.library.domain;

import java.util.Objects;

public record Member(String id, String fullName, MemberType type) {
    public Member {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("El id del socio es obligatorio");
        }
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("El nombre del socio es obligatorio");
        }
        Objects.requireNonNull(type, "El tipo de socio es obligatorio");
    }
}
