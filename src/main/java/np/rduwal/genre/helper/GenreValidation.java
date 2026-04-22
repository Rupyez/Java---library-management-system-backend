package np.rduwal.genre.helper;

import lombok.RequiredArgsConstructor;

import np.rduwal.genre.Exception.DuplicateGenreException;
import np.rduwal.genre.io.GenreRequest;
import np.rduwal.genre.repository.GenreRepository;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GenreValidation {

    private final GenreRepository genreRepository;

    public void validateDuplicateGenre(GenreRequest request) {

        if (genreRepository.existsByCode(request.getCode())) {
            throw new DuplicateGenreException(
                    String.format("Genre with code '%s' already exists", request.getCode())
            );
        }

        if (genreRepository.existsByName(request.getName())) {
            throw new DuplicateGenreException(
                    String.format("Genre with name '%s' already exists", request.getName())
            );
        }
    }
}