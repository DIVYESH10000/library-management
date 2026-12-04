
package com.library.exception;

import com.library.domain.dto.ApiError;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DuplicateIsbnException.class)
    public ResponseEntity<ApiError> handleDuplicateIsbn(
            DuplicateIsbnException exception) {

        ApiError error = new ApiError(exception.getMessage());

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(error);
    }

    @ExceptionHandler(BookNotFoundException.class)
    public ResponseEntity<ApiError> handleBookNotFound(
            BookNotFoundException exception) {

        ApiError error = new ApiError(exception.getMessage());
        /*We take that message and place it inside our standard API error structure.

                So the exception message becomes the JSON response body.*/

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(error);
    }

    @ExceptionHandler(AuthorNotFoundException.class)
    public ResponseEntity<ApiError> handleAuthorNotFound(
            AuthorNotFoundException exception) {

        ApiError error = new ApiError(exception.getMessage());

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(error);
    }


    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidationErrors(MethodArgumentNotValidException exception){
         String errorMessage = exception.getBindingResult()
                 .getFieldErrors()
                 .get(0)
                 .getDefaultMessage();

         ApiError error = new ApiError(errorMessage);

         return ResponseEntity
                 .status(HttpStatus.BAD_REQUEST)
                 .body(error);
    }
}
