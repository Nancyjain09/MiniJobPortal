package com.lms.demo.service;

import com.lms.demo.dto.BookRequest;
import com.lms.demo.dto.BookResponse;
import com.lms.demo.model.Book;
import com.lms.demo.repository.BookRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;

    public BookResponse addBook(BookRequest req) {
        if (bookRepository.existsByIsbn(req.getIsbn())) {
            throw new RuntimeException("ISBN already exists");
        }
        Book book = Book.builder()
                .title(req.getTitle())
                .author(req.getAuthor())
                .isbn(req.getIsbn())
                .totalCopies(req.getTotalCopies())
                .availableCopies(req.getTotalCopies())
                .build();
        Book saved = bookRepository.save(book);
        return toResponse(saved);
    }

    public BookResponse updateBook(Long id, BookRequest req) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found"));
        book.setTitle(req.getTitle());
        book.setAuthor(req.getAuthor());
        // ISBN immutable — do not change it
        // totalCopies change: adjust availableCopies accordingly
        int oldTotal = book.getTotalCopies();
        int diff = req.getTotalCopies() - oldTotal;
        book.setTotalCopies(req.getTotalCopies());
        book.setAvailableCopies(Math.max(0, book.getAvailableCopies() + diff));
        Book saved = bookRepository.save(book);
        return toResponse(saved);
    }

    @Transactional
    public void deleteBook(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found"));
        if (book.getAvailableCopies() < book.getTotalCopies()) {
            // some copies borrowed
            throw new RuntimeException("Cannot delete book: some copies are borrowed");
        }
        bookRepository.delete(book);
    }

    public List<BookResponse> listAll() {
        return bookRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<BookResponse> searchByTitle(String title) {
        return bookRepository.findByTitleContainingIgnoreCase(title).stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<BookResponse> searchByAuthor(String author) {
        return bookRepository.findByAuthorContainingIgnoreCase(author).stream().map(this::toResponse).collect(Collectors.toList());
    }

    public BookResponse getById(Long id) {
        return bookRepository.findById(id).map(this::toResponse).orElseThrow(() -> new RuntimeException("Book not found"));
    }

    private BookResponse toResponse(Book b) {
        return BookResponse.builder()
                .id(b.getId())
                .title(b.getTitle())
                .author(b.getAuthor())
                .isbn(b.getIsbn())
                .totalCopies(b.getTotalCopies())
                .availableCopies(b.getAvailableCopies())
                .build();
    }
}
