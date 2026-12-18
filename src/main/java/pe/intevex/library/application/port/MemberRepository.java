package pe.intevex.library.application.port;

import pe.intevex.library.domain.Member;

import java.util.List;
import java.util.Optional;

public interface MemberRepository {
    List<Member> findAll();
    Optional<Member> findById(String id);
}
