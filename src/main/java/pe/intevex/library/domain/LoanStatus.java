package pe.intevex.library.domain;

public enum LoanStatus {
    ACTIVE, RETURNED;

    public boolean canTransitionTo(LoanStatus next) {
        return this == ACTIVE && next == RETURNED;
    }
}
