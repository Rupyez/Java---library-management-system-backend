package np.rduwal.genre.io;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import np.rduwal.genre.Exception.BookStatus;

import java.math.BigDecimal;
import java.security.Timestamp;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor

public class BookResponse {

    private Long id;
    private String title;
    private String description;
    private String author;
    private String isbn;
    private BigDecimal price;
    private Integer stock;
    private BookStatus status;
    private LocalDateTime publishedDate;
    private Long genreId;
    private Long genreName;
    private Long genreCode;
    private Timestamp createdAt;
    private Timestamp updatedAt;
}
