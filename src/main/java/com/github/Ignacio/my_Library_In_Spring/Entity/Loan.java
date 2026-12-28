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

        @Setter(AccessLevel.NONE)
        @Column(name = "due_date", nullable = false, updatable = false)
        private LocalDateTime dueDate;

        @Column(name = "returned_at")
        private LocalDateTime returnedAt;

        @Builder.Default
        @Column(name = "penalty_applied", nullable = false)
        private boolean penaltyApplied = false;

        @Builder.Default
        private LocalDateTime loanDate = LocalDateTime.now();

        @Builder.Default
        private boolean returned = false;

        @PrePersist
        public void initializeDueDate() {
                if (dueDate == null && loanDate != null) {
                        dueDate = loanDate.plusDays(10);
                }
        }
}
