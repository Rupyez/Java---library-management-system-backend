package np.rduwal.genre.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import np.rduwal.genre.Exception.DuplicateGenreException;
import np.rduwal.genre.Exception.GenreNotFoundException;
import np.rduwal.genre.entity.GenreEntity;

import np.rduwal.genre.helper.GenreValidation;
import np.rduwal.genre.helper.ParentHandling;
import np.rduwal.genre.io.GenreRequest;
import np.rduwal.genre.io.GenreResponse;
import np.rduwal.genre.io.PagedResponse;
import np.rduwal.genre.mapper.GenreMapper;
import np.rduwal.genre.repository.GenreRepository;
import np.rduwal.genre.service.GenreService;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j


public class GenreServiceImpl implements GenreService {

    private final GenreRepository genreRepository;
    private final GenreMapper genreMapper;
    private final GenreValidation genreValidation;
    private final ParentHandling parentHandling;

    // ================= CREATE =================
    @Override
    @Transactional
    public GenreResponse createGenre(GenreRequest request) {
        log.info("Creating genre. code={}, name={}", request.getCode(), request.getName());

        genreValidation.validateDuplicateGenre(request);

        GenreEntity entity = genreMapper.toEntity(request);
        parentHandling.setParentGenreIfPresent(request, entity);

        GenreEntity savedEntity = genreRepository.save(entity);

        log.info("Genre created successfully. id={}", savedEntity.getId());

        return genreMapper.toResponse(savedEntity);
    }

    // ================= GET BY ID =================
    @Override
    public GenreResponse getGenreById(Long id) {
        log.info("Fetching genre with id: {}", id);

        GenreEntity entity = genreRepository.findById(id)
                .orElseThrow(() -> new GenreNotFoundException("Genre not found with id: " + id));

        return genreMapper.toResponse(entity);
    }

    // ================= GET BY CODE =================
    @Override
    public GenreResponse getGenreByCode(String code) {
        log.info("Fetching genre with code: {}", code);

        GenreEntity entity = genreRepository.findByCode(code)
                .orElseThrow(() -> new GenreNotFoundException("Genre not found with code: " + code));

        return genreMapper.toResponse(entity);
    }

    // ================= GET ALL =================
    @Override
    public PagedResponse<GenreResponse> getAllGenres(int page, int size) {
        log.info("Fetching all genres - page={}, size={}", page, size);

        Pageable pageable = PageRequest.of(page, size, Sort.by("displayOrder").ascending());
        Page<GenreEntity> genrePage = genreRepository.findAll(pageable);

        return buildPagedResponse(genrePage);
    }

    // ================= ACTIVE =================
    @Override
    public List<GenreResponse> getAllActiveGenres() {
        log.info("Fetching all active genres");

        return genreMapper.toResponseList(
                genreRepository.findAllIsActiveTrueOrderByDisplayOrderAsc()
        );
    }

    // ================= PARENT =================
    @Override
    public List<GenreResponse> getParentGenres() {
        log.info("Fetching parent genres");

        return genreMapper.toResponseList(
                genreRepository.findAllByParentIsNullOrderByDisplayOrderAsc()
        );
    }

    // ================= SUB GENRES =================
    @Override
    public List<GenreResponse> getSubGenres(Long parentId) {
        log.info("Fetching sub genres for parent id={}", parentId);

        if (!genreRepository.existsById(parentId)) {
            throw new GenreNotFoundException("Parent genre not found with id: " + parentId);
        }

        return genreMapper.toResponseList(
                genreRepository.findAllByParentGenreIdOrderByDisplayOrderAsc(parentId)
        );
    }

    // ================= TREE =================
    @Override
    public List<GenreResponse> getAllParentGenresWithSubGenres() {
        log.info("Fetching parent genres with sub genres");

        return genreMapper.toResponseList(
                genreRepository.findAllParentGenresWithSubGenres()
        );
    }

    // ================= SEARCH =================
    @Override
    public PagedResponse<GenreResponse> searchGenres(String keyword, int page, int size) {
        log.info("Searching genres with keyword={}", keyword);

        Pageable pageable = PageRequest.of(page, size, Sort.by("displayOrder").ascending());
        Page<GenreEntity> genrePage = genreRepository.searchByKeyword(keyword, pageable);

        return buildPagedResponse(genrePage);
    }

    // ================= UPDATE =================
    @Override
    @Transactional
    public GenreResponse updateGenre(Long id, GenreRequest request) {
        log.info("Updating genre id={}", id);

        GenreEntity entity = genreRepository.findById(id)
                .orElseThrow(() -> new GenreNotFoundException("Genre not found with id: " + id));

        // Validate code
        if (!entity.getCode().equals(request.getCode()) &&
                genreRepository.existsByCode(request.getCode())) {
            throw new DuplicateGenreException(
                    "Genre with code '" + request.getCode() + "' already exists"
            );
        }

        // Validate name
        if (!entity.getName().equals(request.getName()) &&
                genreRepository.existsByName(request.getName())) {
            throw new DuplicateGenreException(
                    "Genre with name '" + request.getName() + "' already exists"
            );
        }

        genreMapper.updateEntityFromRequest(request, entity);

        // Handle parent
        if (request.getParentGenreId() != null) {

            if (request.getParentGenreId().equals(id)) {
                throw new IllegalArgumentException("Genre cannot be its own parent");
            }

            GenreEntity parent = genreRepository.findById(request.getParentGenreId())
                    .orElseThrow(() ->
                            new GenreNotFoundException("Parent genre not found with id: " + request.getParentGenreId())
                    );

            entity.setParentGenre(parent);
        }

        GenreEntity updated = genreRepository.save(entity);

        log.info("Genre updated successfully id={}", updated.getId());

        return genreMapper.toResponse(updated);
    }

    // ================= DELETE =================
    @Override
    @Transactional
    public void deleteGenre(Long id) {
        log.info("Deleting genre id={}", id);

        GenreEntity entity = genreRepository.findById(id)
                .orElseThrow(() -> new GenreNotFoundException("Genre not found with id: " + id));

        if (entity.getSubGenres() != null && !entity.getSubGenres().isEmpty()) {
            throw new IllegalArgumentException("Cannot delete genre with sub-genres");
        }

        genreRepository.delete(entity);

        log.info("Genre deleted successfully id={}", id);
    }

    // ================= PAGINATION =================
    private PagedResponse<GenreResponse> buildPagedResponse(Page<GenreEntity> page) {
        return PagedResponse.<GenreResponse>builder()
                .content(genreMapper.toResponseList(page.getContent()))
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .build();
    }
}