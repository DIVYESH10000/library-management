package com.library.services;

import com.library.TestDataUtil;
import com.library.domain.dto.BookResponse;
import com.library.domain.dto.CreateBookRequest;
import com.library.domain.entity.AuthorEntity;
import com.library.domain.entity.BookEntity;
import com.library.domain.repository.AuthorRepository;
import com.library.domain.repository.BookRepository;
import com.library.exception.AuthorNotFoundException;
import com.library.exception.BookNotFoundException;
import com.library.exception.DuplicateIsbnException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;

    public BookService(BookRepository bookRepository, AuthorRepository authorRepository) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
    }


    @Transactional(readOnly = true)
    public List<BookResponse> getAllBooks() {
        return bookRepository.findAll()
                .stream()
                .map(this::toBookResponse)
                .toList();
    }


    @Transactional(readOnly = true)
    public BookResponse getBookByIsbn(String isbn) {
        BookEntity book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new BookNotFoundException(
                        "Book with ISBN " + isbn + " was not found"
                ));

        return toBookResponse(book);
    }

    public boolean existsByIsbn(String isbn) {
        return bookRepository.existsByIsbn(isbn);
    }



    @Transactional
    public BookResponse createBook(CreateBookRequest request) {
        // 1. Check whether a book with this ISBN already exists.
        if (bookRepository.existsByIsbn(request.isbn())){
            throw new DuplicateIsbnException(
                    "A book with ISBN " + request.isbn() + " already exists"
            );
        }

        // 2. Retrieve the author using the author ID from the request.
        AuthorEntity author = authorRepository.findById(request.authorId())
                .orElseThrow(() -> new AuthorNotFoundException(
                        "Author with ID " + request.authorId() + " was not found"
                ));

        // 3. Create a BookEntity using the request data and retrieved author.
        BookEntity bookToSave = BookEntity.builder()
                .isbn(request.isbn())
                .title(request.title())
                .author(author)
                .build();

        // 4. Save the BookEntity.
        BookEntity savedBook = bookRepository.save(bookToSave);

        // 5. Convert the saved entity into BookResponse and return it.
        return toBookResponse(savedBook);

    }

    private BookResponse toBookResponse(BookEntity book) {
        return new BookResponse(
                book.getId(),
                book.getIsbn(),
                book.getTitle(),
                book.getAuthor().getName()
        );
    }
}