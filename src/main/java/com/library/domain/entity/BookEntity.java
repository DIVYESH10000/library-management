package com.library.domain.entity;

import jakarta.persistence.*;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
@Entity

@Table(name = "books")
public class BookEntity {


    // Gives each database row a numeric primary key
    @Id
    @SequenceGenerator(
            name = "book_id_seq",
            sequenceName = "book_id_seq",
            allocationSize = 1
    )
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "book_id_seq"
    )
    private Long id;


    // unique = true prevents duplicate ISBN values in the database.
    @Column(nullable = false, unique = true)
    private String isbn;


    //  The title must not be null in the database.
    @Column(nullable = false)
    private String title;



    // Each book is associated with an AuthorEntity.
//    @ManyToOne(cascade = CascadeType.ALL)
//    @JoinColumn(name = "author_id")

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    private AuthorEntity author;
}
