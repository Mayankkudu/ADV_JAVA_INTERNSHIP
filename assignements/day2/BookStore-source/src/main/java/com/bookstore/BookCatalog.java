package com.bookstore;

import java.util.*;

public final class BookCatalog {

    private BookCatalog() {
    }

    public static final List<Book> BOOKS = List.of(
            new Book("b1", "Clean Code", "Robert C. Martin", 499),
            new Book("b2", "Effective Java", "Joshua Bloch", 799),
            new Book("b3", "Head First Java", "Kathy Sierra", 650),
            new Book("b4", "The Alchemist", "Paulo Coelho", 299),
            new Book("b5", "Wings of Fire", "A. P. J. Abdul Kalam", 350),
            new Book("b6", "Atomic Habits", "James Clear", 599)
    );

    public static Book find(String id) {
        return BOOKS.stream()
                .filter(b -> b.id().equals(id))
                .findFirst()
                .orElse(null);
    }
}
