package com.codewithmosh.store.common.exceptions;

public class CategoryNotFoundException extends ResourceNotFoundException {
    public CategoryNotFoundException() {
        super("Category not found");
    }
    public CategoryNotFoundException(String message) {
        super(message);
    }
}
