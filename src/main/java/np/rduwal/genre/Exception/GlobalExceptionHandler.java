package np.rduwal.genre.Exception;

import lombok.extern.slf4j.Slf4j;
import np.rduwal.genre.Exception.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // ✅ Common error builder
    private ResponseEntity<ApiErrorResponse> buildError(HttpStatus status, String message, String errorCode) {

        ApiErrorResponse error = ApiErrorResponse.builder()
                .status(status.value())
                .message(message)
                .errorCode(errorCode)
                .timestamp(LocalDateTime.now())
                .build();

        return new ResponseEntity<>(error, status);
    }

    // ✅ Genre Not Found
    @ExceptionHandler(GenreNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleGenreNotFound(GenreNotFoundException ex) {
        log.error("Genre not found: {}", ex.getMessage());
        return buildError(
                HttpStatus.NOT_FOUND,
                ex.getMessage(),
                ex.getErrorCode().name()
        );
    }

    // ✅ Duplicate Genre
    @ExceptionHandler(DuplicateGenreException.class)
    public ResponseEntity<ApiErrorResponse> handleDuplicateGenre(DuplicateGenreException ex) {
        log.error("Duplicate genre: {}", ex.getMessage());
        return buildError(
                HttpStatus.CONFLICT,
                ex.getMessage(),
                ex.getErrorCode().name()
        );
    }

    // ✅ Generic Exception
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleGenericException(Exception ex) {
        log.error("Unexpected error", ex);
        return buildError(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Something went wrong",
                ErrorCode.INTERNAL_SERVER_ERROR.name()
        );
    }

    @ExceptionHandler(BookNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleBookNotFound(BookNotFoundException ex) {
        log.error("Book not found: {}", ex.getMessage());
        return buildError(
                HttpStatus.INTERNAL_SERVER_ERROR,
                ex.getMessage(),
                ErrorCode.INTERNAL_SERVER_ERROR.name()
        );
    }

    @ExceptionHandler(DuplicateGenreException.class)
    public ResponseEntity<ApiErrorResponse> handleDuplicateBook(DuplicateBookException ex) {
        log.error("Duplicate Book: {}", ex.getMessage());
        return buildError(
                HttpStatus.CONFLICT,
                ex.getMessage(),
                ex.getErrorCode().name()
        );
    }

}