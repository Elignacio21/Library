package com.github.Ignacio.my_Library_In_Spring.DTOs.loan;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO for loan item requests.
 */
@Getter
@Setter
@Builder
public class LoanItemRequest {
        @NotNull
        @Positive
        private Long bookId;

        @NotNull
        @Positive
        private Integer stock;

}
