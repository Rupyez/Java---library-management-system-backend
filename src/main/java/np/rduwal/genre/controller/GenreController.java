package np.rduwal.genre.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import np.rduwal.genre.io.GenreRequest;
import np.rduwal.genre.io.GenreResponse;
import np.rduwal.genre.io.PagedResponse;
import np.rduwal.genre.service.GenreService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1.0/genre")
@Slf4j

public class GenreController {

    private final GenreService genreService;


    @PostMapping("/create")
    public ResponseEntity<GenreResponse> createGenre(@Valid @RequestBody GenreRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(genreService.createGenre(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<GenreResponse> getGenreById(@PathVariable Long id){
        log.info("Get genre by id: {}", id);
        return ResponseEntity.ok(genreService.getGenreById(id));
    }

    @GetMapping
    public ResponseEntity<PagedResponse<GenreResponse>> getAllGenres(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ){
        log.info("REST request to get all genres - page: {}, size:{}", page, size);
        return ResponseEntity.ok(genreService.getAllGenres(page, size));
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<GenreResponse> getGenreByCode(@PathVariable String code){
        log.info("Rest request to get genre by code: {}", code);
        return ResponseEntity.ok(genreService.getGenreByCode(code));
    }

    @GetMapping("/active")
    public ResponseEntity<List<GenreResponse>> getAllActiveGenres(){
        log.info("Rest request to get all active genres.");
        return ResponseEntity.ok(genreService.getAllActiveGenres());
    }


    @GetMapping("/parents")
    public ResponseEntity<List<GenreResponse>> getParentGenre(){
        log.info("Rest request to get all parent genre");
        return ResponseEntity.ok(genreService.getParentGenres());
        
    }

    @GetMapping("/{parentId}/sub-genres")
    public ResponseEntity<List<GenreResponse>> getSubGenres(@PathVariable Long parentId){
        log.info("Rest request to get sub gernes for parent id:{}", parentId);
        return ResponseEntity.ok(genreService.getSubGenres(parentId));
    }

    @GetMapping("/search")
    public ResponseEntity<PagedResponse<GenreResponse>> searchGenres(
            @RequestParam String keyword,
            @RequestParam (defaultValue =  "0") int page,
            @RequestParam(defaultValue = "10") int size
    ){
        log.info("Rest request to search genres with keyword: {}", keyword);
        return  ResponseEntity.ok(genreService.searchGenres(keyword, page, size));
    }

    @PutMapping("/{id}")
    public ResponseEntity<GenreResponse> updateGenre(
            @PathVariable Long id,
            @Valid @RequestBody GenreRequest request
    ){
        log.info("Rest request to update genre with id:{}", id);
        return ResponseEntity.ok(genreService.updateGenre(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<GenreResponse> deleteGenre(@PathVariable Long id){
        log.info("Rest request to delete genre with id:{}", id);
        genreService.deleteGenre(id);
        return ResponseEntity.noContent().build();
    }

}
