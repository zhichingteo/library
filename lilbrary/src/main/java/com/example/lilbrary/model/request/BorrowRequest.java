package com.example.lilbrary.model.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BorrowRequest {

    @NotNull(message = "borrowerId is required")
    private UUID borrowerId;

    @NotNull(message = "bookId is required")
    private UUID bookId;
}
