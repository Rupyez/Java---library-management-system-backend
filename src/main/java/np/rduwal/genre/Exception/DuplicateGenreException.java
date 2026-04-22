package np.rduwal.genre.Exception;

import lombok.Getter;

import static np.rduwal.genre.Exception.ErrorCode.*;

@Getter
public class DuplicateGenreException extends RuntimeException{

    private final ErrorCode errorCode;

    public DuplicateGenreException(String message){
        super(message);
        this.errorCode = ErrorCode.DUPLICATE_GENRE;
    }

}
