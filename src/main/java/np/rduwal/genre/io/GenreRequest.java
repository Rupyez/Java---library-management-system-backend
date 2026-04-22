package np.rduwal.genre.io;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GenreRequest {

    @NotBlank(message = "Code must not be blank")
    @Size(min = 2, max = 20, message = "Code must be between 2 and 20 characters")
    @Pattern(regexp = "^[A-Z0-9\\-]+$", message = "Code must contain only uppercase letters, numbers, and hyphens")
    private String code;

    @NotBlank(message = "Name must not be blank")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    @NotNull(message = "Display order must not be null")
    @Min(value = 1, message = "Display order must be at least 1")
    @Max(value = 9999, message = "Display order must not exceed 9999")
    private Integer displayOrder;

    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    private String description;

    private Long parentGenreId;

    @NotNull(message = "isActive must not be null")
    private Boolean isActive = true;
}