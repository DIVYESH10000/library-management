package com.library.services;

import com.library.domain.dto.BookResponse;
import com.library.domain.dto.CreateBookRequest;
import com.library.domain.entity.AuthorEntity;
import com.library.domain.entity.BookEntity;
import com.library.domain.repository.AuthorRepository;
import com.library.domain.repository.BookRepository;
import com.library.exception.AuthorNotFoundException;
import com.library.exception.BookNotFoundException;
import com.library.exception.DuplicateIsbnException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private AuthorRepository authorRepository;

    @InjectMocks
    private BookService bookService;

    private BookEntity book;

    @BeforeEach
    void setUp() {
        AuthorEntity author = AuthorEntity.builder()
                .name("Robert C. Martin")
                .age(73)
                .build();

        book = BookEntity.builder()
                .id(1L)
                .isbn("9780134685991")
                .title("Clean Code")
                .author(author)
                .build();
    }

    // findAll() book method
    @Test
    void getAllBooksShouldReturnBookResponses() {
        when(bookRepository.findAll()).thenReturn(List.of(book));

        List<BookResponse> result = bookService.getAllBooks();

        assertThat(result).containsExactly(
                new BookResponse(
                        1L,
                        "9780134685991",
                        "Clean Code",
                        "Robert C. Martin"
                )
        );
    }

    // getBookByIsbn returns BookResponse
    @Test
    void getBookByIsbnShouldReturnBookResponseWhenFound() {
        when(bookRepository.findByIsbn(book.getIsbn()))
                .thenReturn(Optional.of(book));

        BookResponse result = bookService.getBookByIsbn(book.getIsbn());

        assertThat(result).isEqualTo(
                new BookResponse(
                        1L,
                        "9780134685991",
                        "Clean Code",
                        "Robert C. Martin"
                )
        );
    }

    @Test
    void getBookByIsbnShouldThrowExceptionWhenNotFound() {
        when(bookRepository.findByIsbn("0000000000000"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(
                () -> bookService.getBookByIsbn("0000000000000")
        )
                .isInstanceOf(BookNotFoundException.class)
                .hasMessageContaining("0000000000000");
    }

    // Successful creation
    @Test
    void createShouldSaveBookWhenIsbnDoesNotExists(){

        CreateBookRequest request = new CreateBookRequest(
                "9780134685991",
                "Clean Code",
                1L
        );


        when(bookRepository.existsByIsbn(request.isbn())).thenReturn(false); // Pretend that the book does not exist in the database
        when(authorRepository.findById(1L)).thenReturn(Optional.of(book.getAuthor()));
        when(bookRepository.save(any(BookEntity.class))).thenReturn(book);

        BookResponse result = bookService.createBook(request);

        assertThat(result).isEqualTo(
                new BookResponse(
                        1L,
                        "9780134685991",
                        "Clean Code",
                        "Robert C. Martin"
                )
        );

        verify(bookRepository).save(any(BookEntity.class));
    }


    // Duplicate ISBN
    @Test
    void createBookShouldThrowExceptionWhenIsbnAlreadyExists() {

        CreateBookRequest request = new CreateBookRequest(
                "9780134685991",
                "Clean Code",
                1L
        );

        when(bookRepository.existsByIsbn(request.isbn())).thenReturn(true);
        assertThatThrownBy(
                () -> bookService.createBook(request)

        ).isInstanceOf(DuplicateIsbnException.class)
                .hasMessageContaining(request.isbn());

        verify(authorRepository, never() ).findById(anyLong());
        verify(bookRepository, never() ).save(any(BookEntity.class));

        /*
        • verify(authorRepository, never()).findById(anyLong()):
        This checks your mock authorRepository to ensure findById was called 0 times with any Long ID.

        • verify(bookRepository, never()).save(any(BookEntity.class)):
         This checks your mock bookRepository to ensure save was called 0 times with any BookEntity object.
        */
    }

    // Author does not exist
    @Test
    void createBookShouldThrowExceptionWhenIsbnDoesNotExist(){
        CreateBookRequest request = new CreateBookRequest(
                "9780134685991",
                "Clean Code",
                1L
        );

        // check for isbn
        when(bookRepository.existsByIsbn(request.isbn())).thenReturn(false);
        // check for author
        when(authorRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(
                () -> bookService.createBook(request)

        ).isInstanceOf(AuthorNotFoundException.class)
                .hasMessageContaining("1");

    }
}
