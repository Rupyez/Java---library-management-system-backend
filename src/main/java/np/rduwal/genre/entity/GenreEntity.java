package np.rduwal.genre.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "genres", indexes = {
        @Index(name = "idx_genre_code", columnList = "code", unique = true)
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GenreEntity extends BaseEntity {

    @NotBlank
    @Size(max = 50)
    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @NotBlank
    @Size(max = 150)
    @Column(nullable = false, length = 150)
    private String name;

    @Size(max = 500)
    @Column(length = 500)
    private String description;

    @Min(0)
    private Integer displayOrder;

    // Self-referencing parent
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private GenreEntity parentGenre;

    // Children
    @Builder.Default
    @OneToMany(mappedBy = "parentGenre", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<GenreEntity> subGenres = new ArrayList<>();

    // Reverse relation for books
    @Builder.Default
    @OneToMany(mappedBy = "genre", fetch = FetchType.LAZY)
    private List<BookEntity> books = new ArrayList<>();

    // --- Helper Methods (VERY IMPORTANT) ---

    public void addSubGenre(GenreEntity subGenre) {
        subGenres.add(subGenre);
        subGenre.setParentGenre(this);
    }

    public void removeSubGenre(GenreEntity subGenre) {
        subGenres.remove(subGenre);
        subGenre.setParentGenre(null);
    }
}