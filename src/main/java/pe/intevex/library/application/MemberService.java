package pe.intevex.library.application;

import org.springframework.stereotype.Service;
import pe.intevex.library.application.port.MemberRepository;
import pe.intevex.library.domain.Member;
import pe.intevex.library.domain.exception.MemberNotFoundException;

import java.util.List;

@Service
public class MemberService {
    private final MemberRepository members;

    public MemberService(MemberRepository members) {
        this.members = members;
    }

    public List<Member> findAll() {
        return members.findAll();
    }

    public Member getById(String id) {
        return members.findById(id).orElseThrow(() -> new MemberNotFoundException(id));
    }
}
