package com.github.Ignacio.my_Library_In_Spring.DTOs.loan;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * DTO for multiple loan requests.
 */
@Getter
@Setter
@Builder
public class MultipleLoanRequest {
        @NotNull(message = "User ID must not be null")
        @Positive(message = "User ID must be a positive number")
        private Long idUser;

        @Valid
        @NotEmpty
        private List<LoanItemRequest> bookIds;

}
