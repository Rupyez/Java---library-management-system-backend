package np.rduwal.genre.repository;

import np.rduwal.genre.entity.GenreEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface GenreRepository extends JpaRepository<GenreEntity, Long> {

    Optional<GenreEntity> findByCode(String code);
    Boolean existsByCode(String code);
    Boolean existsByName(String name);
    List<GenreEntity> findAllByParentIsNullOrderByDisplayOrderAsc();
    List<GenreEntity>  findAllByParentGenreIdOrderByDisplayOrderAsc(Long parentGenreId);
    List<GenreEntity> findAllIsActiveTrueOrderByDisplayOrderAsc();

    @Query("SELECT g FROM GenreEntity g WHERE " +
    "LOWER(g.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
     "LOWER(g.code) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<GenreEntity> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

    @Query("SELECT g FROM GenreEntity g LEFT JOIN FETCH g:subGenres WHERE G.parentGenre IS NULL")
    List<GenreEntity> findAllParentGenresWithSubGenres();
}
