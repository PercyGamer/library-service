package pe.intevex.library.infrastructure.persistence;

import org.springframework.stereotype.Repository;
import pe.intevex.library.application.port.MemberRepository;
import pe.intevex.library.domain.Member;
import pe.intevex.library.domain.MemberType;

import java.util.*;

@Repository
public class InMemoryMemberRepository implements MemberRepository {
    private final List<Member> members = List.of(
            new Member("M-1", "Ana Torres", MemberType.STUDENT),
            new Member("M-2", "Carlos Ruiz", MemberType.TEACHER),
            new Member("M-3", "Lucía Vega", MemberType.STUDENT));

    @Override
    public List<Member> findAll() {
        return members;
    }

    @Override
    public Optional<Member> findById(String id) {
        return members.stream().filter(member -> member.id().equals(id)).findFirst();
    }
}
