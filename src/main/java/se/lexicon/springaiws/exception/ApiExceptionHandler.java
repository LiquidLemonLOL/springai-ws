package se.lexicon.springaiws.exception;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

// simple exception handler, HTTP status assigned to custom exceptions + setting properties for built-in
@RestControllerAdvice
public class ApiExceptionHandler {


    @ExceptionHandler(InvalidDocumentException.class)
    public ProblemDetail handleInvalidDocumentException(InvalidDocumentException err) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT, err.getMessage());
    }

    @ExceptionHandler(MaxUploadExceededException.class)
    public ProblemDetail handleMaxUploadExceededException(MaxUploadExceededException err) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONTENT_TOO_LARGE, "The file is too large (max: 5 MB)");
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail handleConstraintViolationException(ConstraintViolationException err) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Invalid request");
        detail.setProperty("errors", err.getConstraintViolations().stream()
                .collect(Collectors.toMap(v -> v.getPropertyPath().toString(),
                        ConstraintViolation::getMessage, (a, b) -> a )));
        return detail;
    }

}
