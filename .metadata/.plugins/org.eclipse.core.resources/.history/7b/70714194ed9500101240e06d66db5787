package com.lms.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.lms.demo.model.Book;
import com.lms.demo.model.BorrowRecord;
import com.lms.demo.model.User;

import java.util.List;

@Repository
public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, Long> {

    // all borrow records of a user
    List<BorrowRecord> findByUser(User user);

    // active borrow records of a user (still borrowed)
    List<BorrowRecord> findByUserAndStatus(User user, BorrowRecord.Status status);

    // check if a book is currently borrowed by a user
    boolean existsByUserAndBookAndStatus(User user, Book book, BorrowRecord.Status status);

    // count active borrows of a user (limit 5 rule)
    long countByUserAndStatus(User user, BorrowRecord.Status status);
}
