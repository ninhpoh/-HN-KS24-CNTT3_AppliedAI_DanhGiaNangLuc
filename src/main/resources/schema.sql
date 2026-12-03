-- Lược đồ LibraHub (H2 chế độ MySQL). Chạy lại mỗi lần ứng dụng khởi động.
DROP TABLE IF EXISTS loans;
DROP TABLE IF EXISTS books;

CREATE TABLE books (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    title            VARCHAR(200) NOT NULL,
    author           VARCHAR(120) NOT NULL,
    genre            VARCHAR(20)  NOT NULL,
    published_year   INT          NOT NULL,
    total_copies     INT          NOT NULL,
    available_copies INT          NOT NULL
);

CREATE TABLE loans (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    book_id      BIGINT       NOT NULL,
    reader_email VARCHAR(150) NOT NULL,
    borrowed_at  DATE         NOT NULL,
    due_date     DATE         NOT NULL,
    returned_at  DATE,
    renew_count  INT          NOT NULL DEFAULT 0,
    CONSTRAINT fk_loans_book FOREIGN KEY (book_id) REFERENCES books (id)
);
