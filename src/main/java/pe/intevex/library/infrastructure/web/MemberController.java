package pe.intevex.library.infrastructure.web;

import org.springframework.web.bind.annotation.*;
import pe.intevex.library.application.MemberService;
import pe.intevex.library.application.LoanService;
import pe.intevex.library.infrastructure.web.dto.*;

import java.util.List;

@RestController
@RequestMapping("/members")
public class MemberController {
    private final MemberService members;
    private final LoanService loans;

    public MemberController(MemberService members, LoanService loans) {
        this.members = members;
        this.loans = loans;
    }

    @GetMapping
    public List<MemberResponse> findAll() {
        return members.findAll().stream().map(MemberResponse::from).toList();
    }

    @GetMapping("/{id}")
    public MemberResponse findById(@PathVariable String id) {
        return MemberResponse.from(members.getById(id));
    }

    @GetMapping("/{id}/loans")
    public List<LoanResponse> loans(@PathVariable String id) {
        return loans.findByMember(id).stream().map(LoanResponse::from).toList();
    }
}
