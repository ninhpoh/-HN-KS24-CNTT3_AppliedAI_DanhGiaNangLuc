package vn.rikkei.libra.book;

public record BookResponse(Long id, String title, String author, String genre,
                           Integer publishedYear, Integer totalCopies, Integer availableCopies) {

    public static BookResponse from(Book b) {
        return new BookResponse(b.getId(), b.getTitle(), b.getAuthor(), b.getGenre(),
                b.getPublishedYear(), b.getTotalCopies(), b.getAvailableCopies());
    }
}
