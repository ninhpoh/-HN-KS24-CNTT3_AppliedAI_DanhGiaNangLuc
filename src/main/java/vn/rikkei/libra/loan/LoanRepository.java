package vn.rikkei.libra.loan;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanRepository extends JpaRepository<Loan, Long> {

    List<Loan> findByReaderEmailOrderByDueDateAscIdAsc(String readerEmail);
}
