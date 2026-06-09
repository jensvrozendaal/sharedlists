package nl.jensvanrozendaal.sharedlistsapimvp.exception;

public class UnauthorizedException extends RuntimeException {
    public UnauthorizedException(String message) {
        super(message);
    }
}
