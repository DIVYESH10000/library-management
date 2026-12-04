package com.library.domain.repository;

import com.library.domain.entity.BookEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// the entity this repository manages, primaryKey type
public interface BookRepository extends JpaRepository<BookEntity, Long> {

    // I get the basic crud and some other methods provided by JPA ERepository, but
    // I am writing a custom method

    boolean existsByIsbn(String isbn);


    Optional<BookEntity> findByIsbn(String isbn);
}
