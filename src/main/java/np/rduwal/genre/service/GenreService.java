package np.rduwal.genre.service;

import np.rduwal.genre.io.*;
import java.util.List;

public interface GenreService {

    GenreResponse createGenre(GenreRequest request);
    GenreResponse getGenreById(Long id);
    GenreResponse getGenreByCode(String code);

    PagedResponse<GenreResponse> getAllGenres(int page, int size);

    List<GenreResponse> getAllActiveGenres();
    List<GenreResponse> getParentGenres();
    List<GenreResponse> getSubGenres(Long parentId);
    List<GenreResponse> getAllParentGenresWithSubGenres();

    PagedResponse<GenreResponse> searchGenres(String keyword, int page, int size);
    GenreResponse updateGenre(Long id, GenreRequest request);
    void deleteGenre(Long id);
}