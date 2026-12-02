package com.bookstore;

public final class Book {

    private final String id;
    private final String title;
    private final String author;
    private final double price;

    public Book(String id, String title, String author, double price) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.price = price;
    }

    public String id() {
        return id;
    }

    public String title() {
        return title;
    }

    public String author() {
        return author;
    }

    public double price() {
        return price;
    }
}
