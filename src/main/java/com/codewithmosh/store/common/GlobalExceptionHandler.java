package com.codewithmosh.store.common;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleUnreadableMessage()
    {
        return ResponseEntity.badRequest().body(
                new ApiError(HttpStatus.BAD_REQUEST.value(), "Invalid Request Body", null));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidationErrors(
            MethodArgumentNotValidException exception) {

        Map<String, String> errors = new HashMap<>();
        exception.getBindingResult().getFieldErrors().forEach(
                error -> errors.put(error.getField(), error.getDefaultMessage()));

        return ResponseEntity.badRequest().body(
                new ApiError(HttpStatus.BAD_REQUEST.value(), "Validation failed", errors));
    }
}
/*
HttpMessageNotReadableException:
--------------------------------
Thrown by Spring when the request body is not present or cannot be read or parsed into the expected object.
e.g: Nobody sent at all, Malformed JSON, Wrong type (e.g., string instead of object)
Note: empty json {} will not throw it, it is a valid JSON

We can prevent HttpMessageNotReadableException by making the request body optional.
@RequestBody(required = false)...
*/
/*
@ControllerAdvice: any time an exception is thrown in any of our controllers, this class will catch
that exception.
Without this global exception handler, we must create an exception handler method in each controller
which is repetitive

@Valid (or @Validated) triggers Bean Validation on your DTO objects.
If validation fails (e.g., @NotNull, @Size, etc.), Spring throws a MethodArgumentNotValidException
before your controller method is called.

Your @ControllerAdvice with:
@ExceptionHandler(MethodArgumentNotValidException.class)
catches this exception globally, so you can handle it in one place.
In your code, you are collecting the field errors into a Map<String,String>:
error -> errors.put(error.getField(), error.getDefaultMessage())

Returns a 400 Bad Request with a JSON body mapping field names to error messages.

Without this class, or if we just remove @ControllerAdvice, we will see in Postman an empty response
instead of for example:
{
    "productId": "must not be null"
}
*/