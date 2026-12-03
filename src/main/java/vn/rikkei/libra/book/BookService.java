package vn.rikkei.libra.book;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.rikkei.libra.common.BadRequestException;
import vn.rikkei.libra.common.PageResponse;
import vn.rikkei.libra.common.ResourceNotFoundException;

@Service
@Transactional(readOnly = true)
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public PageResponse<BookResponse> search(String genre, String keyword, int page, int size) {
        if (page < 0 || size < 1 || size > 50) {
            throw new BadRequestException("page phải >= 0, size từ 1 đến 50");
        }
        String kw = keyword == null || keyword.isBlank() ? null : keyword.trim();
        String g = genre == null || genre.isBlank() ? null : genre.trim().toUpperCase();
        return PageResponse.from(bookRepository.search(g, kw, PageRequest.of(page, size, Sort.by("id")))
                .map(BookResponse::from));
    }

    public BookResponse getById(Long id) {
        return bookRepository.findById(id).map(BookResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sách id=" + id));
    }
}
