package com.example.lilbrary.controller;

import com.example.lilbrary.model.request.BorrowRequest;
import com.example.lilbrary.model.response.BaseResponse;
import com.example.lilbrary.service.BorrowTransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/borrow")
@RequiredArgsConstructor
public class BorrowTransactionController {

    private final BorrowTransactionService service;

    @GetMapping("/all")
    @Operation(summary = "List all borrow transactions")
    @ApiResponse(responseCode = "200", description = "List of all borrow transactions")
    public ResponseEntity<BaseResponse> listBorrowedBooks() {
        return new ResponseEntity<>(service.listBorrowedBooks(), HttpStatus.OK);
    }

    @PostMapping
    @Operation(summary = "Borrow a book")
    @ApiResponse(responseCode = "200", description = "Book borrowed successfully")
    public ResponseEntity<BaseResponse> borrowBook(@RequestBody BorrowRequest request) {
        return new ResponseEntity<>(service.borrowBook(request), HttpStatus.OK);
    }

    @PutMapping("/{borrowerId}/book/{bookId}/return")
    @Operation(summary = "Return a borrowed book")
    @ApiResponse(responseCode = "200", description = "Book returned successfully")
    public ResponseEntity<BaseResponse> returnBook(
            @PathVariable UUID borrowerId,
            @PathVariable UUID bookId
    ) {
        return new ResponseEntity<>(service.returnBook(borrowerId, bookId), HttpStatus.OK);
    }
}
