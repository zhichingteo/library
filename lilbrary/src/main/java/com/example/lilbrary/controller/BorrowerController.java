package com.example.lilbrary.controller;

import com.example.lilbrary.model.request.BorrowerRequest;
import com.example.lilbrary.model.response.BaseResponse;
import com.example.lilbrary.service.BorrowerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("borrower")
@Tag(name = "Borrower Controller", description = "Operations related to borrower management")
public class BorrowerController {
    private final BorrowerService borrowerService;

    @GetMapping("/all")
    @Operation(summary = "List all borrowers with optional filters")
    public ResponseEntity<BaseResponse> getAllBorrowers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name,asc") String[] sort,
            @RequestParam(required = false) List<String> search
    ) {
        return new ResponseEntity<>(borrowerService.getAllBorrowers(page, size, sort, search), HttpStatus.OK);
    }

    @GetMapping("/{borrowerId}")
    @Operation(summary = "Get borrower by ID")
    public ResponseEntity<BaseResponse> getBorrowerById(@PathVariable UUID borrowerId) {
        return new ResponseEntity<>(borrowerService.getBorrowerById(borrowerId), HttpStatus.OK);
    }

    @PostMapping
    @Operation(summary = "Create new borrower")
    @ApiResponse(responseCode = "201", description = "Borrower created successfully")
    public ResponseEntity<BaseResponse> createBorrower(@RequestBody BorrowerRequest request) {
        return new ResponseEntity<>(borrowerService.createBorrower(request), HttpStatus.CREATED);
    }

    @PutMapping("/{borrowerId}")
    @Operation(summary = "Update borrower details")
    public ResponseEntity<BaseResponse> updateBorrower(
            @PathVariable UUID borrowerId,
            @RequestBody BorrowerRequest request
    ) {
        return new ResponseEntity<>(borrowerService.updateBorrower(borrowerId, request), HttpStatus.OK);
    }

    @DeleteMapping("/{borrowerId}")
    @Operation(summary = "Delete borrower")
    public ResponseEntity<BaseResponse> deleteBorrower(@PathVariable UUID borrowerId) {
        return new ResponseEntity<>(borrowerService.deleteBorrower(borrowerId), HttpStatus.OK);
    }
}
