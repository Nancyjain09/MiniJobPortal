package com.lms.demo.service;

import com.lms.demo.dto.BorrowRequest;
import com.lms.demo.dto.BorrowResponse;
import com.lms.demo.dto.ReturnRequest;
import com.lms.demo.model.Book;
import com.lms.demo.model.BorrowRecord;
import com.lms.demo.model.User;
import com.lms.demo.repository.BookRepository;
import com.lms.demo.repository.BorrowRecordRepository;
import com.lms.demo.repository.UserRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BorrowService {

    private final BorrowRecordRepository borrowRecordRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    @Transactional
    public BorrowResponse borrowBook(BorrowRequest req, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        Book book = bookRepository.findById(req.getBookId())
                .orElseThrow(() -> new EntityNotFoundException("Book not found"));

        // check available copies
        if (book.getAvailableCopies() <= 0) {
            throw new IllegalStateException("No copies available");
        }

        // check limit (max 5)
        long activeBorrows = borrowRecordRepository.countByUserAndStatus(user, BorrowRecord.Status.BORROWED);
        if (activeBorrows >= 5) {
            throw new IllegalStateException("Borrowing limit reached (max 5)");
        }

        // check if already borrowed same book
        if (borrowRecordRepository.existsByUserAndBookAndStatus(user, book, BorrowRecord.Status.BORROWED)) {
            throw new IllegalStateException("You already borrowed this book");
        }

        // create record
        BorrowRecord record = BorrowRecord.builder()
                .user(user)
                .book(book)
                .borrowDate(LocalDateTime.now())
                .status(BorrowRecord.Status.BORROWED)
                .build();

        borrowRecordRepository.save(record);

        // decrement copies
        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookRepository.save(book);

        return BorrowResponse.builder()
                .id(record.getId())
                .bookTitle(book.getTitle())
                .borrowDate(record.getBorrowDate())
                .returnDate(record.getReturnDate())
                .status(record.getStatus().name())
                .build();
    }

    @Transactional
    public BorrowResponse returnBook(ReturnRequest req, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        BorrowRecord record = borrowRecordRepository.findById(req.getBorrowRecordId())
                .orElseThrow(() -> new EntityNotFoundException("Borrow record not found"));

        if (!record.getUser().getId().equals(user.getId())) {
            throw new IllegalStateException("You can only return your own borrowed books");
        }

        if (record.getStatus() == BorrowRecord.Status.RETURNED) {
            throw new IllegalStateException("Book already returned");
        }

        record.setStatus(BorrowRecord.Status.RETURNED);
        record.setReturnDate(LocalDateTime.now());
        borrowRecordRepository.save(record);

        // increment available copies
        Book book = record.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        bookRepository.save(book);

        return BorrowResponse.builder()
                .id(record.getId())
                .bookTitle(book.getTitle())
                .borrowDate(record.getBorrowDate())
                .returnDate(record.getReturnDate())
                .status(record.getStatus().name())
                .build();
    }

    public List<BorrowResponse> history(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        return borrowRecordRepository.findByUser(user).stream()
                .map(record -> BorrowResponse.builder()
                        .id(record.getId())
                        .bookTitle(record.getBook().getTitle())
                        .borrowDate(record.getBorrowDate())
                        .returnDate(record.getReturnDate())
                        .status(record.getStatus().name())
                        .build())
                .collect(Collectors.toList());
    }

    public List<BorrowResponse> activeBorrows(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        return borrowRecordRepository.findByUserAndStatus(user, BorrowRecord.Status.BORROWED).stream()
                .map(record -> BorrowResponse.builder()
                        .id(record.getId())
                        .bookTitle(record.getBook().getTitle())
                        .borrowDate(record.getBorrowDate())
                        .returnDate(record.getReturnDate())
                        .status(record.getStatus().name())
                        .build())
                .collect(Collectors.toList());
    }
}
