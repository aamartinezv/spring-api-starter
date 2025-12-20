package com.codewithmosh.store.common.exceptions;

import com.stripe.exception.AuthenticationException;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidationErrors(
            MethodArgumentNotValidException exception) {

        Map<String, String> errors = new HashMap<>();
        exception.getBindingResult().getFieldErrors().forEach(
                error -> errors.put(error.getField(), error.getDefaultMessage()));

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                new ApiError(HttpStatus.BAD_REQUEST.value(), "Validation failed", errors));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleUnreadableMessage()
    {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                new ApiError(HttpStatus.BAD_REQUEST.value(), "Invalid Request Body", null));
    }


    @ExceptionHandler(CartEmptyException.class)
    public ResponseEntity<ApiError> handleCartEmpty(CartEmptyException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ApiError(HttpStatus.BAD_REQUEST.value(), ex.getMessage()));
    }

    @ExceptionHandler(SignatureVerificationException.class)
    public ResponseEntity<Void> handleSignatureException(SignatureVerificationException ex) {
        //We must log it during production and for all others exceptions, not recommended to return a body for security purpose
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
    }

    @ExceptionHandler(StripeException.class)
    public ResponseEntity<ApiError> handleStripeException(StripeException ex) {
        //We must log it during production and for all others exceptions, not recommended to return the body with ex.getMessager() for security purpose
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                new ApiError(HttpStatus.BAD_REQUEST.value(),
                        "Unable to initialize checkout. Please try again later or contact support")
        );
    }

    @ExceptionHandler(PaymentIntegrationException.class)
    public ResponseEntity<ApiError> handlePaymentException(PaymentIntegrationException ex) {
    // Log the specific error for debugging, but return a generic message to avoid leaking technical details like SDK versions.
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiError(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                        "An internal error occurred while processing the payment integration"));
    }

    //BadCredentialsException is thrown automatically if the username or password are incorrect, it is pre-created, and caught by this annotation method
    //We are creating this exception handler because AuthenticationManager is sending 403 instead of 401 in case of invalid credentials, we need to return 401 instead
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiError> handleBadCredentialsException() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ApiError(HttpStatus.UNAUTHORIZED.value(),
                        "Invalid username or password")); // Hardcoded user-friendly message
    }

    //ProductNotFoundException, OrderNotFoundException, ... extends ResourceNotFoundException
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(ResourceNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                new ApiError(HttpStatus.NOT_FOUND.value(), ex.getMessage())
        );
    }

    @ExceptionHandler(AccessDeniedException.class)  // 403
    public ResponseEntity<ApiError> handleAccessDenied(AccessDeniedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).
                body(new ApiError(HttpStatus.FORBIDDEN.value(),
                        "You do not have permission to perform this action"));
    }

    //Why no @ExceptionHandler AuthenticationException (401) ? read notes below

//    @ExceptionHandler(RuntimeException.class)
//    public ResponseEntity<ApiError> handleAnyRuntimeException(RuntimeException ex) {
//        // Log the error here!, note that catching it like this will prevent it from showing the error in console, that is why if we don't log, we must remove this so we can see the errors in console
//        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                .body(new ApiError(HttpStatus.INTERNAL_SERVER_ERROR.value(),
//                        "An unexpected internal error occurred."));
//    }
}
/*

Why no @ExceptionHandler AuthenticationException (401) ?
It is mostly "useless" (or rather, ineffective) to create a @ExceptionHandler
for the generic AuthenticationException because of the Request Lifecycle.

1. The "Front Gate" vs. "Inside the Office"

Spring Security is like a building with a high-security Front Gate (the Filter Chain)
and Offices (your Controllers).

Most 401s happen at the Front Gate: If a user has no JWT, an expired JWT, or a fake JWT,
the Security Filters stop them. The request never reaches the "Office."

The Problem: The @ExceptionHandler in your @RestControllerAdvice only watches what
happens inside the Office. It cannot "hear" exceptions that happen at the Front Gate.

| Exception Type                        | Where it Usually Happens | Correct Way to Handle                         |
| ------------------------------------- | ------------------------ | --------------------------------------------- |
| AuthenticationException (No/Bad JWT)  | Filter Chain (Outside)   | AuthenticationEntryPoint in SecurityConfig    |
| BadCredentialsException (Login logic) | Controller (Inside)      | `@ExceptionHandler` in `RestControllerAdvice` |
| AccessDeniedException (Permissions)   | Controller (Inside)      | `@ExceptionHandler` in `RestControllerAdvice` |


*/
/*
1. Three Levels of Exception Handling in Spring

Level 1: Local Controller (@ExceptionHandler in controller)

Handles exceptions thrown by methods inside that controller only.
Use it for unique responses specific to one controller.
Downside:
    Code duplication if the same exception occurs in multiple controllers.
    You cannot catch an exception in a controller’s @ExceptionHandler if the exception
    is thrown by a method outside that controller; otherwise, you would have to duplicate
    the handler in every controller where the exception might occur.

Level 2: Global Controller Advice (@RestControllerAdvice)

Handles exceptions application-wide.
Ideal for most exceptions (e.g., OrderNotFoundException, AccessDeniedException, StripeException).

Benefits:

Write once, apply everywhere.
Guarantees consistent error structure (ApiError) for the frontend.
Helps maintain transaction integrity — exceptions still roll back properly.

Level 3: Default Spring Boot Handler (BasicErrorController)

Used when no custom handler exists.
Returns generic error pages or JSON (500 Internal Server Error).
Downside: May leak internal details, poor UX.

Final Note:

The "Override" Rule (Specific Local Messaging)
While we move 99% of things to the Global Handler for peace of mind, you must keep an
Exception Handler inside a specific Controller if you need that Controller to respond differently
than the rest of the app.

The Logic: Spring always checks the Local Controller first. If it finds a match there,
it stops searching and never even looks at the Global Handler.
The Use Case: Imagine your app has a "Public Search" and an "Admin Dashboard."

If an Order is missing in the Admin Dashboard,
you want a Global 404 error saying "Order ID #123 not found."
If an Order is missing in the Public Search, for security reasons,
you might want a specific local message saying "No results found for your search criteria" without revealing it was a database ID failure.
*/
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