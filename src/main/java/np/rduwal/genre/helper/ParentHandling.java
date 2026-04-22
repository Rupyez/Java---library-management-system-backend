package np.rduwal.genre.helper;

import lombok.RequiredArgsConstructor;
import np.rduwal.genre.Exception.GenreNotFoundException; // keep consistent with your package
import np.rduwal.genre.entity.GenreEntity;
import np.rduwal.genre.io.GenreRequest;
import np.rduwal.genre.repository.GenreRepository;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ParentHandling {

    private final GenreRepository genreRepository;

    public void setParentGenreIfPresent(GenreRequest request, GenreEntity entity) {

        Long parentId = request.getParentGenreId();

        if (parentId == null) {
            return;
        }

        GenreEntity parent = genreRepository.findById(parentId)
                .orElseThrow(() -> new GenreNotFoundException(
                        String.format("Parent genre not found with id: %d", parentId)
                ));

        entity.setParentGenre(parent);
    }
}