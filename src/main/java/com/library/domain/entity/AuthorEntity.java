package com.library.domain.entity;

import jakarta.persistence.*;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
//@Data
//Lombok's @Data generates getters, setters, toString(), equals(), and hashCode().

//For JPA entities, automatically generated toString(), equals(),
//and hashCode() can cause problems with relationships, especially lazy-loaded associations and bidirectional relationships.

@Getter
@Setter

@Builder
@Entity

@Table(name = "authors")
public class AuthorEntity {


    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE,
            generator = "author_id_seq")
    private Long id;

    private String name;

    private Integer age;
}
