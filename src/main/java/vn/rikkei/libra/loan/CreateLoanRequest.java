package vn.rikkei.libra.loan;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateLoanRequest(
        @NotNull(message = "bookId là bắt buộc") Long bookId,
        @NotBlank(message = "readerEmail là bắt buộc") @Email(message = "Email không hợp lệ") String readerEmail) {
}
