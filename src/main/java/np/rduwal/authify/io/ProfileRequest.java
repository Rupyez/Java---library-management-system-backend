package np.rduwal.authify.io;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor


public class ProfileRequest {

    @NotBlank(message = "Name should not be empty")
    private String name;

    @NotNull(message = "Invalid Email")
    private String email;

    @Size(min = 6, message = "Password must be at least 6 characters.")
    private String password;
    private Boolean isAccountVerified;
}
