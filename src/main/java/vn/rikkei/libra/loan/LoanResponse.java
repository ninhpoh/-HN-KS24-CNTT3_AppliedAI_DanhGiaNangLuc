package vn.rikkei.libra.loan;

import java.time.LocalDate;

public record LoanResponse(Long id, Long bookId, String bookTitle, String readerEmail,
                           LocalDate borrowedAt, LocalDate dueDate, LocalDate returnedAt, Integer renewCount) {

    /** Gọi trong transaction: book là LAZY. */
    public static LoanResponse from(Loan l) {
        return new LoanResponse(l.getId(), l.getBook().getId(), l.getBook().getTitle(), l.getReaderEmail(),
                l.getBorrowedAt(), l.getDueDate(), l.getReturnedAt(), l.getRenewCount());
    }
}
