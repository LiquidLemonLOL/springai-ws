package se.lexicon.springaiws.exception;

public class MaxUploadExceededException extends RuntimeException {
    public MaxUploadExceededException(String message) {
        super(message);
    }
}
