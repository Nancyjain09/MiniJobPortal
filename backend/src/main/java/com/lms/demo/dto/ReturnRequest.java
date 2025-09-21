package com.lms.demo.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReturnRequest {

    @NotNull(message = "Borrow record ID is required")
    private Long borrowRecordId;
}
