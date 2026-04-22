package np.rduwal.genre.Exception;

import lombok.Getter;
import np.rduwal.genre.Exception.ErrorCode;

@Getter
public class GenreNotFoundException extends RuntimeException {

    private final ErrorCode errorCode;

    public GenreNotFoundException(String message) {
        super(message);
        this.errorCode = ErrorCode.GENRE_NOT_FOUND;
    }

}