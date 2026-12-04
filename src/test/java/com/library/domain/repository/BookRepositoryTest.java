package com.library.domain.repository;



import com.library.TestDataUtil;
import com.library.domain.entity.AuthorEntity;
import com.library.domain.entity.BookEntity;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;


//This annotation tells Spring Boot to configure a focused JPA test environment,
// including repository beans and an embedded database such as H2.
@DataJpaTest
public class BookRepositoryTest {

    private final BookRepository underTest;
    private final AuthorRepository authorUnderTest;


    @Autowired
    public BookRepositoryTest(BookRepository underTest, AuthorRepository authorUnderTest) {
        this.underTest = underTest;
        this.authorUnderTest = authorUnderTest;
    }


    @Test
    public void testThatCreatesBookEntityAndRetrievesBook(){

        AuthorEntity author = TestDataUtil.createTestAuthor();
        // First persist the author.
        AuthorEntity savedAuthor = authorUnderTest.save(author);


        BookEntity bookToSave = TestDataUtil.createTestBook(savedAuthor);
        underTest.save(bookToSave);

        boolean result = underTest.existsByIsbn("9780134685991");

        assertThat(result).isTrue();
    }


    @Test
    public void testThatReturnsFalseWhenIsbnDoesNotExist() {

        boolean result = underTest.existsByIsbn("9999999999999");

        assertThat(result).isFalse();
    }

    @Test
    public void testThatBookCanBeRetrievedByIsbn(){
        AuthorEntity author = TestDataUtil.createTestAuthor();
        AuthorEntity savedAuthor = authorUnderTest.save(author);
        BookEntity bookToSave = TestDataUtil.createTestBook(savedAuthor);

        underTest.save(bookToSave);

        Optional<BookEntity> result = underTest.findByIsbn("9780134685991");

        assertThat(result).isPresent();
        assertThat(result.get().getTitle()).isEqualTo("Clean Code");
    }

    @Test
    public void testThatFindAllReturnsSavedBooks() {

        AuthorEntity author = TestDataUtil.createTestAuthor();
        AuthorEntity savedAuthor = authorUnderTest.save(author);

        BookEntity book = TestDataUtil.createTestBook(savedAuthor);
        underTest.save(book);


        List<BookEntity> result = underTest.findAll();// findAll()  inherited form JPA repository, result here is of type List

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getIsbn()).isEqualTo("9780134685991");


    }


    @Test
    void testThatCreatesBookEntityAndRetrievesItById() {
        AuthorEntity author = TestDataUtil.createTestAuthor();
        AuthorEntity savedAuthor = authorUnderTest.save(author);
        BookEntity bookToSave = TestDataUtil.createTestBook(savedAuthor);


        BookEntity savedBook = underTest.save(bookToSave);

        Optional<BookEntity> result =
                underTest.findById(savedBook.getId());

        assertThat(result).isPresent();
        assertThat(result.orElseThrow().getTitle())
                .isEqualTo("Clean Code");
    }











}
//@DataJpaTest normally runs each test inside a transaction that rolls back afterward.
// This keeps the test database isolated, so the book saved in this test should be the only book present
//Each test gets its own transactional test context, and its changes are rolled back afterward.
// That's why findAll() can expect exactly one book in that test.