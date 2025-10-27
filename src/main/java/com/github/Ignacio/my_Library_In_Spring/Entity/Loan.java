package com.github.Ignacio.my_Library_In_Spring.Entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Entity that represent a loan of book
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Loan {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @Positive
        private Integer stock;

        @ManyToOne
        @JoinColumn(name = "book_id")
        private Book book;

        @ManyToOne
        @JoinColumn(name ="user_id")
        private User user;

        private LocalDateTime returnDate;

        @Builder.Default
        private LocalDateTime loanDate = LocalDateTime.now();

        @Builder.Default
        private boolean returned = false;
}
