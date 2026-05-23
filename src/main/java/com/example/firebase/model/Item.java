package com.example.firebase.model;

// Lombok annotations auto-generate boilerplate at compile time.
// Without Lombok you'd write getters, setters, and constructors manually — very verbose.
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// @Data = getters + setters + toString + equals + hashCode
// @NoArgsConstructor = public Item() {}
// @AllArgsConstructor = public Item(String id, String name, ...) {}
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Item {

    // In Java, every field must declare its type explicitly.
    // String in Java is a class (not a primitive), so it can be null.
    private String id;
    private String name;
    private String description;
    private String ownerId; // Firebase Auth UID of the user who created this item
}
