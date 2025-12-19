package com.codewithmosh.store.common.exceptions;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;

import java.util.Map;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiError
{
    private final int status;
    private final String message;
    private Map<String, String> errors; //errors are only for field-specific validation errors (like email, password, name in forms).

    public ApiError(int status, String message) {
        this.status = status;
        this.message = message;
    }

    public ApiError(int status, String message, Map<String, String> errors) {
        this.status = status;
        this.message = message;
        this.errors = errors;
    }
}

/*
International standard that is also compatible with React:

status → HTTP status code (always include)
message → human-readable global message (toast / alert)
errors → field-specific errors (fieldName → error text), or null if none (it should never be a simple string.)

✅ Shape 1: With field errors

{
  "status": 400,
  "message": "Validation failed",
  "errors": {
    "email": "Enter a valid email",
    "password": "Password must be at least 8 characters"
  }
}

✅ Shape 2: Without field errors (errors = null)
{
  "status": 403,
  "message": "You are not authorized",
  "errors": null (there is no field name)
}

*/
/*
Internally, it is:

public final class ApiError {
    private final String error; // notice it is 'final' (immutable)

    // The "Canonical Constructor"
    public ApiError(String error) {
        this.error = error;
    }

    // A getter (but in records, it doesn't use the 'get' prefix) (not getError() !)
    public String error() {
        return this.error;
    }

    // Automatically generated:
    // equals() - compares data, not memory address
    // hashCode()
    // toString() - returns "ApiError[error=message]"
}

*/

