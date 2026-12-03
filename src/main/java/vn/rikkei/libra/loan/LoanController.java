package vn.rikkei.libra.loan;

import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @PostMapping
    public ResponseEntity<LoanResponse> borrow(@Valid @RequestBody CreateLoanRequest req) {
        LoanResponse res = loanService.borrow(req);
        return ResponseEntity.created(URI.create("/api/loans/" + res.id())).body(res);
    }

    @PostMapping("/{id}/return")
    public LoanResponse returnBook(@PathVariable Long id) {
        return loanService.returnBook(id);
    }

    @PostMapping("/{id}/renew")
    public LoanResponse renew(@PathVariable Long id) {
        return loanService.renew(id);
    }
}
