package exceptions;

public class NotRightYearException extends RuntimeException {
    public NotRightYearException (String message){
        super(message);
    }
}
