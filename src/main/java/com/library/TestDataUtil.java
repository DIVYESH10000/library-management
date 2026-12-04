package com.library;

import com.library.domain.entity.AuthorEntity;
import com.library.domain.entity.BookEntity;

public final class TestDataUtil {

    private TestDataUtil(){

    }


    public static AuthorEntity createTestAuthor() {
        return AuthorEntity.builder().name("Robert C. Martin").age(73).build();
    }

    public static BookEntity createTestBook(AuthorEntity author) {
        return BookEntity.builder().isbn("9780134685991").title("Clean Code").author(author).build();
    }
}
