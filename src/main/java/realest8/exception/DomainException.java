package realest8.exception;

public class DomainException extends RuntimeException {

    public DomainException(String message) {
        super(message);
    }

    private DomainException(String message, Throwable cause) {
        super(message, cause);
    }
}
