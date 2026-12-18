package pe.intevex.library.infrastructure.web.dto;

import pe.intevex.library.domain.*;

public record MemberResponse(String id, String fullName, MemberType type, int maxLoans, int loanDays) {
    public static MemberResponse from(Member member) {
        return new MemberResponse(member.id(), member.fullName(), member.type(),
                member.type().getMaxLoans(), member.type().getLoanDays());
    }
}
