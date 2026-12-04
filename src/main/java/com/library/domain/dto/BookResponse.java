package com.library.domain.dto;


/*
DTO	                  Direction	           Purpose
CreateBookRequest	 Client → API	Data required to create a book  CreateBookRequest only validates the incoming fields
BookResponse	     API → Client	Data returned after retrieving or creating a book
*/
public record BookResponse(
        Long id,
        String isbn,
        String title,
        String authorName
) {
}


/*
A BookEntity represents how a book is stored in the database. A BookResponse represents the data your API sends to the client.
- id: database identifier
- isbn: book's ISBN
- title: book title
- authorName: author's name, rather than exposing the entire AuthorEntity
Java records automatically provide a constructor, accessors, and value-based methods such as equals(), hashCode(), and toString()
*/