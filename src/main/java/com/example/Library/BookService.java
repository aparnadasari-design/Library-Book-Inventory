package com.example.Library;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.stereotype.Service;

@Service
public class BookService {

    private final List<Book> books = new ArrayList<>();
    private final AtomicInteger counter = new AtomicInteger(1);

    public List<Book> search(String title, String author, String category) {
        return books.stream()
                .filter(b -> title == null || b.getTitle().toLowerCase().contains(title.toLowerCase()))
                .filter(b -> author == null || b.getAuthor().toLowerCase().contains(author.toLowerCase()))
                .filter(b -> category == null || b.getCategory().equalsIgnoreCase(category))
                .toList();
    }

    public Book getById(int id) {
        return books.stream()
                .filter(b -> b.getId() == id)
                .findFirst()
                .orElseThrow(() -> new BookNotFoundException(id));
    }

    public Book create(Book book) {
        validateCopies(book);
        book.setId(counter.getAndIncrement());
        books.add(book);
        return book;
    }

    public Book update(int id, Book updated) {
        Book existing = getById(id);
        validateCopies(updated);
        existing.setTitle(updated.getTitle());
        existing.setAuthor(updated.getAuthor());
        existing.setCategory(updated.getCategory());
        existing.setTotalCopies(updated.getTotalCopies());
        existing.setAvailableCopies(updated.getAvailableCopies());
        return existing;
    }

    public void delete(int id) {
        Book b = getById(id);
        if (b.getAvailableCopies() < b.getTotalCopies()) {
            throw new IllegalStateException("Cannot delete: some copies are currently issued");
        }
        books.remove(b);
    }

    public synchronized Book issue(int id) {
        Book b = getById(id);
        if (b.getAvailableCopies() <= 0) {
            throw new IllegalStateException("No copies available to issue");
        }
        b.setAvailableCopies(b.getAvailableCopies() - 1);
        return b;
    }

    public synchronized Book returnCopy(int id) {
        Book b = getById(id);
        if (b.getAvailableCopies() >= b.getTotalCopies()) {
            throw new IllegalStateException("All copies are already returned");
        }
        b.setAvailableCopies(b.getAvailableCopies() + 1);
        return b;
    }
    private void validateCopies(Book b) {
        if (b.getAvailableCopies() > b.getTotalCopies()) {
            throw new IllegalArgumentException("availableCopies must be between 0 and totalCopies");
        }
    }
}