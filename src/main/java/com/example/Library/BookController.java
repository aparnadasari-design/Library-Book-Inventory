package com.example.Library;

import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/books")
public class BookController {
	private static final Logger log = LoggerFactory.getLogger(BookController.class);

    private final BookService service;

    public BookController(BookService service) {
        this.service = service;
    }

    @GetMapping
    public List<Book> getAllBooks(@RequestParam(required = false) String title,
                                  @RequestParam(required = false) String author,
                                  @RequestParam(required = false) String category) {
        return service.search(title, author, category);
    }

    @GetMapping("/{id}")
    public Book getOne(@PathVariable int id) {
        return service.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Book create(@Valid @RequestBody Book book) {
        Book saved = service.create(book);
        log.info("Book created with id: {}", saved.getId());
        return saved;
    }

    @PutMapping("/{id}")
    public Book update(@PathVariable int id, @Valid @RequestBody Book book) {
        log.info("Updating book with id: {}", id);
        Book updated = service.update(id, book);
        log.info("Book updated successfully: id={}, title={}", updated.getId(), updated.getTitle());
        return updated;
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable int id) {
        log.info("Deleting book with id: {}", id);
        service.delete(id);
        log.info("Book deleted successfully with id: {}", id);
        return Map.of("message", "Book deleted successfully", "id", id);
    }
    
    @PostMapping("/{id}/issue")
    public Book issue(@PathVariable int id) {
        log.info("Issuing book with id: {}", id);
        Book b = service.issue(id);
        log.info("Book issued: id={}, availableCopies={}", b.getId(), b.getAvailableCopies());
        return b;
    }

    @PostMapping("/{id}/return")
    public Book returnBook(@PathVariable int id) {
        log.info("Returning book with id: {}", id);
        Book b = service.returnCopy(id);
        log.info("Book returned: id={}, availableCopies={}", b.getId(), b.getAvailableCopies());
        return b;
    }
   }