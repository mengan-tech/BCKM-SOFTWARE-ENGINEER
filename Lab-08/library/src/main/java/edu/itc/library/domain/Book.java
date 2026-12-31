package edu.itc.library.domain;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Book {
    @Id
    private String isbn;

    private String title;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "book_isbn", nullable = false)
    private List<Copy> copies = new ArrayList<>();

    protected Book() {}

    public Book(String isbn, String title) {
        this.isbn = isbn;
        this.title = title;
    }

    public String isbn() {
        return isbn;
    }

    public String title() {
        return title;
    }

    public Copy addCopy(String barcode, String shelf) {
        Copy copy = new Copy(barcode, shelf);
        copies.add(copy);
        return copy;
    }

    public List<Copy> copies() {
        return List.copyOf(copies);
    }
}