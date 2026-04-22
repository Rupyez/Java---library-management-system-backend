package np.rduwal.genre.Exception;
import static np.rduwal.genre.Exception.ErrorCode.*;

import lombok.Getter;

@Getter
public class DuplicateBookException extends RuntimeException{

    private final ErrorCode errorCode;

    public DuplicateBookException(String message){
        super(message);
        this.errorCode = ErrorCode.DUPLICATE_GENRE;

    }
}
