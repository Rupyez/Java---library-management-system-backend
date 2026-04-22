package np.rduwal.genre.controller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import np.rduwal.genre.Exception.BookStatus;
import np.rduwal.genre.io.BookRequest;
import np.rduwal.genre.io.BookResponse;
import np.rduwal.genre.io.PagedResponse;
import np.rduwal.genre.service.BookService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@Slf4j
@RestController
@RequestMapping("/api/v1.0/books")
@RequiredArgsConstructor

public class BookController {
    private final BookService bookService;

    @PostMapping
    public ResponseEntity<BookResponse> createBook(@Valid @RequestBody BookRequest request){
        log.info("Rest request to create book with ISBN: {}", request.getIsbn());
        return ResponseEntity.status(HttpStatus.CREATED).body(bookService.createBook(request));

    }

    @GetMapping("/{id}")
    public ResponseEntity<BookResponse> getBookById(@PathVariable Long id){
        log.info("Rest request to get book by id: {}", id);
        return ResponseEntity.ok(bookService.getBookById(id));
    }

    @GetMapping("/isbn/{isbn}")
    public ResponseEntity<BookResponse> getBookByIsbn(@PathVariable String isbn){
        log.info("Rest request to get book by ISBN: {}", isbn);
        return ResponseEntity.ok(bookService.getBookByIsbn(isbn));

    }

    @GetMapping("/genre/{genreId}")
    public ResponseEntity<PagedResponse<BookResponse>> getBookByGenre(
            @PathVariable Long genreId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ){
        log.info("Rest request to get books by genre id:{}", genreId);
        return ResponseEntity.ok(bookService.getBookByGenre(genreId, page, size));
    }

    @GetMapping("/genre/{genreId}/status/{status}")
    public ResponseEntity<PagedResponse<BookResponse>> getBookByGenreAndStatus(
            @PathVariable Long genreId,
            @PathVariable BookStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ){
        log.info("Rest request to get books by genre id: {} and status:{}", genreId, status);
        return ResponseEntity.ok(bookService.getBookByGenreAndStatus(genreId, status, page, size));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<PagedResponse<BookResponse>> getBookByStatus(
            @PathVariable BookStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ){
        log.info("Rest request to get books by status: {}", status);
        return ResponseEntity.ok(bookService.getBookByStatus(status, page, size));
    }

    @GetMapping("/price-range")
    public ResponseEntity<PagedResponse<BookResponse>> getBookByPriceRange(
            @RequestParam BigDecimal minPrice,
            @RequestParam BigDecimal maxPrice,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size

            ){
        log.info("Rest request to get books by price range: {} - {}", minPrice, maxPrice);
        return ResponseEntity.ok(bookService.getBookByPriceRange(minPrice, maxPrice, page, size));
    }


    @GetMapping
    public ResponseEntity<PagedResponse<BookResponse>> getAllBooks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ){
        log.info("Rest request to get all books");
        return ResponseEntity.ok(bookService.getAllBooks(page, size));
    }


    @GetMapping("/search")
    public ResponseEntity<PagedResponse<BookResponse>> searchBooks(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ){
        log.info("Rest request to search books with keyword: {}", keyword);
        return ResponseEntity.ok(bookService.searchBooks(keyword, page, size));
    }


    @PutMapping("/{id}")
    public ResponseEntity<BookResponse> updateBook(
            @PathVariable Long id,
            @Valid @RequestBody BookRequest request
    ){
        log.info("Rest request to update book with id");
        return ResponseEntity.ok(bookService.updateBook(id, request));
    }


    @PatchMapping("/{id}/status")
    public ResponseEntity<BookResponse> updateBookStatus(
            @PathVariable Long id,
            @RequestParam BookStatus status
            ){
        log.info("Rest request to update status of book id:{} to {}", id);
        return ResponseEntity.ok(bookService.updateBookStatus(id, status));
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id){
        log.info("Rest request to delete book with id:{}", id);
        bookService.deleteBook(id);
        return ResponseEntity.noContent().build();
    }

}
