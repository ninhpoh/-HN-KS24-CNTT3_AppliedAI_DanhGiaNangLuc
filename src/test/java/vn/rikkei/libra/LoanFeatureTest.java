package vn.rikkei.libra;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import vn.rikkei.libra.book.Book;
import vn.rikkei.libra.book.BookRepository;
import vn.rikkei.libra.loan.Loan;
import vn.rikkei.libra.loan.LoanRepository;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class LoanFeatureTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private LoanRepository loanRepository;

    @Test
    void searchBooks_byTitleOrAuthor_caseInsensitive() throws Exception {
        mvc.perform(get("/api/books").param("keyword", "holmes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].title").value("Sherlock Holmes Toàn Tập"));

        mvc.perform(get("/api/books").param("keyword", "hawking"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)));
    }

    @Test
    void borrowAndReturn_shouldSet14DaysDueDateAndRestoreCopies() throws Exception {
        Book book = bookRepository.findById(1L).orElseThrow();
        int initialAvailable = book.getAvailableCopies();
        LocalDate expectedDue = LocalDate.now().plusDays(14);

        String body = """
                {"bookId": 1, "readerEmail": "test.reader@example.com"}
                """;
        mvc.perform(post("/api/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.dueDate").value(expectedDue.toString()));

        // Available copies decreased by 1
        mvc.perform(get("/api/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.availableCopies").value(initialAvailable - 1));

        // Return loan id=1 (active in data.sql) restores availableCopies
        mvc.perform(post("/api/loans/1/return"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.returnedAt").value(LocalDate.now().toString()));

        mvc.perform(get("/api/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.availableCopies").value(initialAvailable));
    }

    @Test
    void renewLoan_successAndLimitAndBoundaryDueToday() throws Exception {
        Book book = bookRepository.findById(1L).orElseThrow();
        Loan loan = new Loan();
        loan.setBook(book);
        loan.setReaderEmail("renew.user@example.com");
        loan.setBorrowedAt(LocalDate.now().minusDays(14));
        loan.setDueDate(LocalDate.now()); // boundary: due today is allowed
        loan.setRenewCount(0);
        loan = loanRepository.save(loan);

        LocalDate firstDue = LocalDate.now().plusDays(7);
        mvc.perform(post("/api/loans/" + loan.getId() + "/renew"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dueDate").value(firstDue.toString()))
                .andExpect(jsonPath("$.renewCount").value(1));

        LocalDate secondDue = firstDue.plusDays(7);
        mvc.perform(post("/api/loans/" + loan.getId() + "/renew"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dueDate").value(secondDue.toString()))
                .andExpect(jsonPath("$.renewCount").value(2));

        // 3rd renew -> 409 RENEW_LIMIT
        mvc.perform(post("/api/loans/" + loan.getId() + "/renew"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("RENEW_LIMIT"));
    }

    @Test
    void renewLoan_errorsFollowPriorityOrder() throws Exception {
        // 404 NOT_FOUND
        mvc.perform(post("/api/loans/99999/renew"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"));

        // 409 ALREADY_RETURNED (loan 3 in data.sql is returned, overdue, renewCount=1)
        mvc.perform(post("/api/loans/3/renew"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("ALREADY_RETURNED"));

        // 409 OVERDUE (loan 2 in data.sql is overdue)
        mvc.perform(post("/api/loans/2/renew"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("OVERDUE"));
    }

    @Test
    void getReaderLoans_sortingStatusLateFeeAndFiltering() throws Exception {
        // an.nguyen@example.com has loan 2 (overdue 6 days) then loan 1 (active)
        mvc.perform(get("/api/readers/an.nguyen@example.com/loans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(2))
                .andExpect(jsonPath("$[0].status").value("OVERDUE"))
                .andExpect(jsonPath("$[0].overdueDays").value(6))
                .andExpect(jsonPath("$[0].lateFee").value(30000))
                .andExpect(jsonPath("$[1].id").value(1))
                .andExpect(jsonPath("$[1].status").value("ACTIVE"))
                .andExpect(jsonPath("$[1].overdueDays").value(0))
                .andExpect(jsonPath("$[1].lateFee").value(0));

        // Filter by status=RETURNED on binh.tran@example.com (loan 3: due -16, returned -12 -> 4 days = 20000)
        mvc.perform(get("/api/readers/binh.tran@example.com/loans").param("status", "RETURNED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].overdueDays").value(4))
                .andExpect(jsonPath("$[0].lateFee").value(20000));

        // Invalid status -> 400 BAD_REQUEST
        mvc.perform(get("/api/readers/an.nguyen@example.com/loans").param("status", "UNKNOWN"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"));

        // Reader with no loans -> 200 []
        mvc.perform(get("/api/readers/nobody@example.com/loans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }
}
