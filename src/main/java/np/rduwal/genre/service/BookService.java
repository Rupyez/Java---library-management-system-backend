package np.rduwal.genre.service;

import np.rduwal.genre.Exception.BookStatus;
import np.rduwal.genre.io.BookRequest;
import np.rduwal.genre.io.BookResponse;
import np.rduwal.genre.io.PagedResponse;
import org.springframework.stereotype.Service;

import java.awt.print.Book;
import java.math.BigDecimal;

@Service
public interface BookService {

    BookResponse createBook(BookRequest request);
    BookResponse getBookById(Long id);
    BookResponse getBookByIsbn(String isbn);
    PagedResponse<BookResponse> getBookByGenre(Long genreId, int page, int size);
    PagedResponse<BookResponse> getBookByStatus(BookStatus status, int page, int size);
    PagedResponse<BookResponse> getBookByGenreAndStatus(Long genreId, BookStatus status, int page, int size);
    PagedResponse<BookResponse> getBookByPriceRange(BigDecimal minPrice, BigDecimal maxPrice, int Page, int Size);
    PagedResponse<BookResponse> getAllBooks(int page, int size);
    PagedResponse <BookResponse> searchBooks(String keyword, int page, int size);
    BookResponse updateBook(Long id, BookRequest request);
    BookResponse updateBookStatus(Long id, BookStatus status);
    void deleteBook(Long id);

}
