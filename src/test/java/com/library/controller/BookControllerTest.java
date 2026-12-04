package com.library.controller;

import com.library.domain.dto.BookResponse;
import com.library.domain.dto.CreateBookRequest;
import com.library.domain.entity.BookEntity;
import com.library.exception.AuthorNotFoundException;
import com.library.exception.BookNotFoundException;
import com.library.exception.DuplicateIsbnException;
import com.library.services.BookService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultMatcher;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookController.class)
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookService bookService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getBookByIsbnShouldReturnBookWhenFound() throws Exception {
        BookResponse bookResponse = new BookResponse(
                1L,
                "9780134685991",
                "Clean Code",
                "Robert C. Martin"
        );

        when(bookService.getBookByIsbn("9780134685991"))
                .thenReturn(bookResponse);

        mockMvc.perform(
                        get("/api/books/isbn/9780134685991")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isbn").value("9780134685991"))
                .andExpect(jsonPath("$.title").value("Clean Code"))
                .andExpect(jsonPath("$.authorName").value("Robert C. Martin"));
    }

    @Test
    void getBookByIsbnShouldReturn404WhenBookNotFound() throws Exception {
        when(bookService.getBookByIsbn("0000000000000"))
                .thenThrow(new BookNotFoundException(
                        "Book with ISBN 0000000000000 was not found"
                ));

        mockMvc.perform(
                        get("/api/books/isbn/0000000000000")
                )
                .andExpect(status().isNotFound());
    }


    @Test
    void getAllBooksShouldReturnListOfBooks() throws Exception {
        List<BookResponse> books = List.of(
                new BookResponse(
                        1L,
                        "9780134685991",
                        "Clean Code",
                        "Robert C. Martin"
                ),
                new BookResponse(
                        2L,
                        "9780132350884",
                        "Clean Architecture",
                        "Robert C. Martin"
                )
        );

        when(bookService.getAllBooks()).thenReturn(books);

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].isbn").value("9780134685991"))
                .andExpect(jsonPath("$[0].title").value("Clean Code"))
                .andExpect(jsonPath("$[1].title").value("Clean Architecture"));
    }


    @Test
    void getAllBooksShouldReturnEmptyListWhenNoBooksExist() throws Exception {
        when(bookService.getAllBooks()).thenReturn(List.of());

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }


    // POST Test
    @Test
    void createBookShouldCreateBookWhenValid() throws Exception {

        CreateBookRequest request = new CreateBookRequest(
                "9780134685991",
                "Clean Code",
                1L
        );

        BookResponse savedBook = new BookResponse(
                1L,
                "9780134685991",
                "Clean Code",
                "Robert C. Martin"
        );

        when(bookService.createBook(request)).thenReturn(savedBook);

        mockMvc.perform(
                post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)) // Converts your Java record into JSON

                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.isbn").value("9780134685991"))
                .andExpect(jsonPath("$.title").value("Clean Code"))
                .andExpect(jsonPath("$.authorName").value("Robert C. Martin"));
    }

    //
    @Test
    void createBookShouldReturn400WhenTitleIsBlank() throws Exception{

        CreateBookRequest request = new CreateBookRequest(
                "9780134685991",
                "",
                1L
        );

        mockMvc.perform(
                post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
        ).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Title is required"));

        verify(bookService, never()).createBook(any(CreateBookRequest.class));
    }

    @Test
    void createBookShouldReturn400WhenIsbnIsBlank() throws Exception {

        CreateBookRequest request = new CreateBookRequest(
                "",
                "Clean Code",
                1L
        );

        mockMvc.perform(
                        post("/api/books")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("ISBN is required"));

        verify(bookService, never()).createBook(any(CreateBookRequest.class));
    }

    @Test
    void createBookShouldReturn400WhenAuthorIdIsMissing() throws Exception {

        CreateBookRequest request = new CreateBookRequest(
                "9780134685991",
                "Clean Code",
                null
        );

        mockMvc.perform(
                        post("/api/books")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Author ID is required"));

        verify(bookService, never()).createBook(any(CreateBookRequest.class));
    }

    // non-existent author ID → HTTP 404 Not Found.
    @Test
    void createBookShouldReturn404WhenAuthorDoesNotExist() throws Exception{
        CreateBookRequest request = new CreateBookRequest(
                "9780134685991",
                "Clean Code",
                999L
        );

        when(bookService.createBook(request)).thenThrow(
                new AuthorNotFoundException(
                        "Author with id 999 was not found"
                )
        );

        mockMvc.perform(
                post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))

        ).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Author with id 999 was not found"));
    }
    // Duplicate ISBN → 409 Conflict
    @Test
    void createBookShouldReturn409WhenIsbnAlreadyExist() throws Exception{

        CreateBookRequest request = new CreateBookRequest(
                "9780134685991",
                "Clean Code",
                999L
        );

        when(bookService.createBook(request)).thenThrow(
                new DuplicateIsbnException("A book with ISBN 9780134685991 already exists")
        );

        mockMvc.perform(
                post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
        ).andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("A book with ISBN 9780134685991 already exists"));

    }


}