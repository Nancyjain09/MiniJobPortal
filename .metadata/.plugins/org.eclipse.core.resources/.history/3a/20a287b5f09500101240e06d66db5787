package com.lms.demo.controller;

import com.lms.demo.dto.BookRequest;
import com.lms.demo.dto.BookResponse;
import com.lms.demo.service.BookService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    // Librarian only - add book
    @PostMapping
    public ResponseEntity<BookResponse> addBook(@Valid @RequestBody BookRequest req) {
        return ResponseEntity.ok(bookService.addBook(req));
    }

    // Librarian only - update book
    @PutMapping("/{id}")
    public ResponseEntity<BookResponse> updateBook(@PathVariable Long id, @Valid @RequestBody BookRequest req) {
        return ResponseEntity.ok(bookService.updateBook(id, req));
    }

    // Librarian only - delete
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteBook(@PathVariable Long id) {
        bookService.deleteBook(id);
        return ResponseEntity.ok().body("Book deleted");
    }

    // All authenticated users - list & search
    @GetMapping
    public ResponseEntity<List<BookResponse>> listAll() {
        return ResponseEntity.ok(bookService.listAll());
    }

    @GetMapping("/search")
    public ResponseEntity<List<BookResponse>> search(@RequestParam(required = false) String title,
                                                     @RequestParam(required = false) String author,
                                                     @RequestParam(required = false) String isbn) {
        if (isbn != null && !isbn.isBlank()) {
            BookResponse b = bookService.getById(bookService.searchByTitle(isbn).stream().findFirst().map(BookResponse::getId).orElseThrow());
            // simpler approach: we can implement findByIsbn in repo; for now return list filtered by isbn
        }
        if (title != null) {
            return ResponseEntity.ok(bookService.searchByTitle(title));
        }
        if (author != null) {
            return ResponseEntity.ok(bookService.searchByAuthor(author));
        }
        return ResponseEntity.ok(bookService.listAll());
    }
}
