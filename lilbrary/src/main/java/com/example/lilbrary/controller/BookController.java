package com.example.lilbrary.controller;

import com.example.lilbrary.constant.Constants;
import com.example.lilbrary.model.request.BookRequest;
import com.example.lilbrary.model.response.BaseResponse;
import com.example.lilbrary.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("book")
@Tag(name = "Book Controller", description = "Operations related to book management")
public class BookController {

    private final BookService bookService;

    @GetMapping("/all")
    @Operation(summary = "Get a list of all books")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved the list of books")
    @ApiResponse(responseCode = "500", description = "Internal server error")
    public ResponseEntity<BaseResponse> listBooks(
            @RequestParam(defaultValue = "0", name = "current-page") int page,
            @RequestParam(defaultValue = "5", name = "page-size") int size,
            @RequestParam(defaultValue = "createdDatetime,desc") String[] sort,
            @RequestParam(required = false) List<String> search
    ) {
        MDC.put(Constants.CONSTANT_MDC_KEY_AUDIT, "BOOK-QUERY");
        return new ResponseEntity<>(bookService.getAllBooks(page, size, sort, search), HttpStatus.OK);
    }

    @GetMapping("/{bookId}")
    @Operation(summary = "Find book by book id")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved book")
    @ApiResponse(responseCode = "500", description = "Internal server error")
    public ResponseEntity<BaseResponse> findBookById(@PathVariable UUID bookId
    ) {
        return new ResponseEntity<>(bookService.getBookById(bookId), HttpStatus.OK);
    }

    @PostMapping
    @Operation(summary = "Create a new book")
    @ApiResponse(responseCode = "201", description = "Successfully created the book")
    @ApiResponse(responseCode = "400", description = "Invalid request data")
    public ResponseEntity<BaseResponse> createBook(@Valid @RequestBody BookRequest request) {
        return new ResponseEntity<>(bookService.registerBook(request), HttpStatus.CREATED);
    }

    @PutMapping("/{bookId}")
    @Operation(summary = "Update an existing book")
    @ApiResponse(responseCode = "200", description = "Book successfully updated")
    public ResponseEntity<BaseResponse> updateBook(
            @PathVariable UUID bookId,
            @Valid @RequestBody BookRequest request) {
        return new ResponseEntity<>(bookService.updateBook(bookId, request), HttpStatus.OK);
    }

    @DeleteMapping("/{bookId}")
    @Operation(summary = "Delete a book by ID")
    @ApiResponse(responseCode = "200", description = "Book successfully deleted")
    public ResponseEntity<BaseResponse> deleteBook(@PathVariable UUID bookId) {
        return new ResponseEntity<>(bookService.deleteBook(bookId), HttpStatus.OK);
    }
}
