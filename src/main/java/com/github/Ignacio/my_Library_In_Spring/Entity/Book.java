package com.github.Ignacio.my_Library_In_Spring.Entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.github.Ignacio.my_Library_In_Spring.DTOs.book.Genre;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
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

    @Version
    private Long version;

    @ManyToOne
    @JoinColumn(name = "author_id")
    @JsonBackReference
    private Author author;

    @NotBlank(message = "editorial not valid")
    private String editorial;

    @NotNull(message = "gender not valid")
    @Enumerated(EnumType.STRING)
    private Genre gender;

    @NotBlank(message = "title not valid")

    private String title;

    @Positive
    @Builder.Default
    private Integer totalCopies = 100;

    @PositiveOrZero
    private Integer availableCopies;

    @PrePersist
    @PreUpdate
    private void calculateAvailability() {
        if (availableCopies == null) {
            availableCopies = totalCopies;
        }
    }

    @Transient
    public boolean isAvailable() {
        return availableCopies != null && availableCopies > 0;
    }

    @OneToMany(mappedBy = "book")
    private List<Loan> loans;

    @Positive
    private Integer yearOfPublication;


}
