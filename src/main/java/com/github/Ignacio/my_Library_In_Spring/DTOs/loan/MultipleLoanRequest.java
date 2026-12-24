package com.github.Ignacio.my_Library_In_Spring.DTOs.loan;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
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
        private Long idUser;

        @Valid
        @NotEmpty
        private List<LoanItemRequest> bookIds;

}
