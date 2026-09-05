package application.exception;

public class DAOConfigException extends RuntimeException {

    public DAOConfigException(String message) {
        super(message);
    }
    public DAOConfigException(String message, Throwable cause) {
        super(message, cause);
    }
    public DAOConfigException(Throwable cause) {
        super(cause);
    }
}
