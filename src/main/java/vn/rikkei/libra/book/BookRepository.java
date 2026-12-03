package vn.rikkei.libra.book;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookRepository extends JpaRepository<Book, Long> {

    /** genre, keyword null nghĩa là không lọc. */
    @Query("select b from Book b where (:genre is null or b.genre = :genre) "
            + "and (:kw is null or lower(b.title) like lower(concat('%', :kw, '%')) "
            + "or lower(b.author) like lower(concat('%', :kw, '%')))")
    Page<Book> search(@Param("genre") String genre, @Param("kw") String keyword, Pageable pageable);

    List<Book> findByAvailableCopiesGreaterThanOrderByIdAsc(int min);
}
