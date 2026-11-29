package com.tournament.model;

/**
 * Small helper with the validation rules shared by the model classes.
 * The '|' character is not allowed because it separates fields in the save file.
 */
public class InputRules {

    private InputRules() {
        // utility class, no objects needed
    }

    public static String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
        if (value.contains("|")) {
            throw new IllegalArgumentException(fieldName + " cannot contain the '|' character.");
        }
        return value.trim();
    }
}
