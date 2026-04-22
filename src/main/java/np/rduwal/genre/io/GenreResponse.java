package np.rduwal.genre.io;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GenreResponse {

    private Long id;
    private String code;
    private String name;
    private String description;
    private Integer displayOrder;
    private Boolean isActive;

    // Instead of full parent object, we expose only parentId
    private Long parentId;

    //Recursive structure for subgenres
    private List<GenreResponse> subGenres;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;


}
