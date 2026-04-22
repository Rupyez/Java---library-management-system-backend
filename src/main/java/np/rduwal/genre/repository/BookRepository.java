package np.rduwal.genre.repository;

import np.rduwal.genre.Exception.BookStatus;
import np.rduwal.genre.entity.BookEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;

@Repository
public interface BookRepository extends JpaRepository<BookEntity, Long> {

    Optional<BookEntity> findByIsbn(String isbn);

    Boolean existByIsbn(String isbn);

    Page<BookEntity> findByAllStatus(BookStatus status, Pageable pageable);
    Page<BookEntity> findByAllGenreId(Long genreId, Pageable pageable);

    @Query("SELECT b FROM BookEntity b WHERE " +
            "LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(b.author) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(b.isbn) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<BookEntity> searchKeyword(@Param("keyword") String keyword, Pageable pageable);


    @Query("SELECT b FROM BookEntity b WHERE " +
            "b.genre.id = :genreId AND " +
            "b.status = :status")
    Page<BookEntity> findAllGenreIdAndStatus(@Param("genreId") Long genreId, @Param("status") BookStatus status, Pageable pageable);


    @Query("SELECT b FROM BookEntity b WHERE " +
        "b.price BETWEEN :minPrice AND :maxPrice")
    Page<BookEntity> findAllByPriceRange(@Param("minPrice")BigDecimal minPrice, @Param("maxPrice") BigDecimal maxPrice, Pageable pageable);


    @Modifying
    @Query("UPDATE BookEntity b SET b.stock = b.stock - 1, " +
            "b.status = CASE WHEN b.stock - 1 = 0 THEN 'OUT_OF_STOCK' ELSE b.status END "+
            "WHERE b.id = :id AND b.stock > 0")
    int decrementStock(@Param("id") Long id);


    @Modifying
    @Query("UPDATE BookEntity b SET b.status = b.stock + 1, " +
        "b.status = CASE WHEN b.status = 'OUT_OF_STOCK' THEN 'AVAILABLE' ELSE b.stock END " +
            "WHERE b.id = :id")
    int incrementStock(@Param("id") Long id);

}
