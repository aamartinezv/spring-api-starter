package com.codewithmosh.store.dtos;

public record ErrorDto(String error) {}

/*
Internally, it is:

public final class ErrorDto {
    private final String error; // notice it is 'final' (immutable)

    // The "Canonical Constructor"
    public ErrorDto(String error) {
        this.error = error;
    }

    // A getter (but in records, it doesn't use the 'get' prefix) (not getError() !)
    public String error() {
        return this.error;
    }

    // Automatically generated:
    // equals() - compares data, not memory address
    // hashCode()
    // toString() - returns "ErrorDto[error=message]"
}

*/

