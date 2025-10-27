package com.github.Ignacio.my_Library_In_Spring.Entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.util.List;

/**
 * Entity that represent a book
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "author_id")
    @JsonBackReference
    private Author author;

    @NotBlank(message = "editorial not valid")
    private String editorial;

    @NotBlank(message = "gender not valid")
    private String gender;

    @NotBlank(message = "title not valid")

    private String title;

    @Positive
    @Builder.Default
    private Integer totalCopies = 100;

    @Positive
    @Builder.Default
    private Integer availableCopies = totalCopies;

    @Builder.Default
    private boolean available = totalCopies > 0;

    @OneToMany(mappedBy = "book")
    private List<Loan> loans;

    @Positive
    private Integer yearOfPublication;


}
