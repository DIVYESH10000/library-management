package com.library.domain.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/*
DTO	                 Direction	           Purpose
CreateBookRequest	Client → API	Data required to create a book
*/
public record CreateBookRequest(

        @NotBlank(message = "ISBN is required")
        String isbn,

        @NotBlank(message = "Title is required")
        @Size(max = 255, message = "Title must not exceed 255 characters")
        String title,

        @NotNull(message = "Author ID is required")
        Long authorId)            {
}
//        Spring can validate the request before it reaches my service, provided the controller uses @Valid