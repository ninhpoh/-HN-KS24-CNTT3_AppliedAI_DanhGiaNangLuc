package vn.rikkei.libra.loan;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/readers")
public class ReaderController {

    private final LoanService loanService;

    public ReaderController(LoanService loanService) {
        this.loanService = loanService;
    }

    @GetMapping("/{email}/loans")
    public List<ReaderLoanResponse> getReaderLoans(@PathVariable String email,
                                                   @RequestParam(required = false) String status) {
        return loanService.getReaderLoans(email, status);
    }
}
