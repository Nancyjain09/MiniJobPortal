package com.lms.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.lms.demo.model.Book;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    // find book by ISBN
    Optional<Book> findByIsbn(String isbn);

    // search by title (case-insensitive contains)
    List<Book> findByTitleContainingIgnoreCase(String title);

    // search by author (case-insensitive contains)
    List<Book> findByAuthorContainingIgnoreCase(String author);
    
    boolean existsByIsbn(String isbn);

}
