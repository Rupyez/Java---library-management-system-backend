package np.rduwal.genre.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import np.rduwal.genre.Exception.BookNotFoundException;
import np.rduwal.genre.Exception.BookStatus;
import np.rduwal.genre.Exception.DuplicateBookException;
import np.rduwal.genre.Exception.GenreNotFoundException;
import np.rduwal.genre.entity.BookEntity;
import np.rduwal.genre.entity.GenreEntity;
import np.rduwal.genre.io.BookRequest;
import np.rduwal.genre.io.BookResponse;
import np.rduwal.genre.io.PagedResponse;
import np.rduwal.genre.mapper.BookMapper;
import np.rduwal.genre.repository.BookRepository;
import np.rduwal.genre.repository.GenreRepository;
import np.rduwal.genre.service.BookService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookServiceImpl implements BookService {
    private final BookMapper bookMapper;
    private final BookRepository bookRepository;
    private final GenreRepository genreRepository;


    //create a method for findBookById
    private BookEntity findBookById(Long id){
        return bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException("Book not found with id: "+ id));
    }


    @Override
    @Transactional
    public BookResponse createBook(BookRequest request) {
        log.info("Creating book with ISBN: {}", request.getIsbn());

        //check isbn exist or not
        if(bookRepository.existByIsbn(request.getIsbn())){
            throw new DuplicateBookException("Book with ISBN '" + request.getIsbn() + "' already exists");
        }

        //Fetch Genre
        GenreEntity genre = genreRepository.findById(request.getGenreId())
                .orElseThrow(() -> new GenreNotFoundException("Genre not found with this id: " + request.getGenreId()));
        BookEntity entity = bookMapper.toEntity(request);

        // ✅ 4. Set relationships + derived fields
        entity.setGenre(genre);
        entity.setStatus(request.getStock() > 0
                ? BookStatus.AVAILABLE
                : BookStatus.OUT_OF_STOCK);

        BookEntity saved = bookRepository.save(entity);
        log.info("Book created successfully with id: {}", saved.getId());

        return bookMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public BookResponse getBookById(Long id) {

        return bookMapper.toResponse(findBookById(id));
    }

    @Override
    @Transactional
    public BookResponse getBookByIsbn(String isbn) {
        log.info("Fetching book with ISBN: {}", isbn);
        return bookMapper.toResponse(
                bookRepository.findByIsbn(isbn)
                        .orElseThrow(() -> new BookNotFoundException("Book not found with isbn: " + isbn))
        );
    }

    @Override
    @Transactional
    public PagedResponse<BookResponse> getBookByGenre(Long genreId, int page, int size) {
        log.info("Fetching books by genre id: {}", genreId);
        // checking and validating genreId
        if(!genreRepository.existsById(genreId)){
            throw new GenreNotFoundException("Genre not found with id: " + genreId);
        }
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return buildPagedResponse(bookRepository.findByAllGenreId(genreId, pageable));
    }

    @Override
    public PagedResponse<BookResponse> getBookByGenreAndStatus(Long genreId, BookStatus status, int page, int size) {
        log.info("Fetching books by genre id: {} and status: {}", genreId, status);
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return buildPagedResponse(bookRepository.findAllGenreIdAndStatus(genreId, status, pageable));
    }

    @Override
    public PagedResponse<BookResponse> getBookByPriceRange(BigDecimal minPrice, BigDecimal maxPrice, int page, int size) {
        log.info("Fetching books by price range: {} - {}", minPrice, maxPrice);
        if(minPrice.compareTo(maxPrice)>0){
            throw new IllegalArgumentException("Min price must be less than or equal to max price.");
        }
        Pageable pageable = PageRequest.of(page, size, Sort.by("price").ascending());
        return buildPagedResponse(bookRepository.findAllByPriceRange(minPrice, maxPrice, pageable));
    }

    @Override
    public PagedResponse<BookResponse> getAllBooks(int page, int size) {
        log.info("Fetching all books - page: {}, size: {}", page, size);
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return buildPagedResponse(bookRepository.findAll(pageable));
    }

    @Override
    public PagedResponse<BookResponse> getBookByStatus(BookStatus status, int page, int size) {
        log.info("Fetching books by status: {}", status);
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return buildPagedResponse(bookRepository.findByAllStatus(status, pageable));
    }

    @Override
    public PagedResponse<BookResponse> searchBooks(String keyword, int page, int size) {
        log.info("Searching books with keyword: {}", keyword);
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return buildPagedResponse(bookRepository.searchKeyword(keyword, pageable));
    }

    @Override
    public BookResponse updateBook(Long id, BookRequest request) {
        log.info("updating book with id: {}", id);

        //validate the book id
        BookEntity entity = findBookById(id);

        if(!entity.getIsbn().equals(request.getIsbn()) && bookRepository.existByIsbn(request.getIsbn())){
          throw new DuplicateBookException("Book with ISBN '" + request.getIsbn() + "' already exists");
        }

        if(!entity.getGenre().getId().equals(request.getGenreId())){
            GenreEntity genre = genreRepository.findById(request.getGenreId())
                    .orElseThrow(() -> new GenreNotFoundException("Genre not found with id: " + request.getGenreId()));
            entity.setGenre(genre);
        }

        bookMapper.updateEntityFromRequest(request, entity);

        if(entity.getStock() == 0){
            entity.setStatus(BookStatus.OUT_OF_STOCK);
        } else if (entity.getStatus() == BookStatus.OUT_OF_STOCK) {
            entity.setStatus(BookStatus.AVAILABLE);

        }

        BookEntity updated = bookRepository.save(entity);
        log.info("Book updated successfully with id: {}", updated.getId());
        return bookMapper.toResponse(updated);

    }

    @Override
    public BookResponse updateBookStatus(Long id, BookStatus status) {
        log.info("updating status of book id: {} to {}", id, status);
        BookEntity entity = findBookById(id);
        entity.setStatus(status);
        BookEntity updated = bookRepository.save(entity);
        return bookMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public void deleteBook(Long id) {
        log.info("Deleting book with id: {}", id);
        BookEntity entity = findBookById(id);
        bookRepository.delete(entity);
        log.info("Book deleted successfully with id: {}", id);

    }

    private PagedResponse<BookResponse> buildPagedResponse(Page<BookEntity> page){
        return PagedResponse.<BookResponse>builder()
                .content(bookMapper.toResponseList(page.getContent()))
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .build();
    }
}
