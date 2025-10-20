package com.example.lilbrary.service;

import com.example.lilbrary.exception.ResourceNotFoundException;
import com.example.lilbrary.exception.ValidationException;
import com.example.lilbrary.model.Book;
import com.example.lilbrary.model.BorrowTransaction;
import com.example.lilbrary.model.Borrower;
import com.example.lilbrary.model.request.BorrowRequest;
import com.example.lilbrary.model.response.BaseResponse;
import com.example.lilbrary.repository.BookRepository;
import com.example.lilbrary.repository.BorrowTransactionRepository;
import com.example.lilbrary.repository.BorrowerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class BorrowTransactionServiceImpl implements BorrowTransactionService {

    private final BorrowTransactionRepository borrowTransactionRepository;
    private final BookRepository bookRepository;
    private final BorrowerRepository borrowerRepository;

    @Override
    public BaseResponse listBorrowedBooks() {
        List<BorrowTransaction> transactions = borrowTransactionRepository.findAll();
        return BaseResponse.builder()
                .status(HttpStatus.OK.value())
                .code(HttpStatus.OK)
                .message("Borrow transactions retrieved successfully.")
                .result(transactions)
                .build();
    }

    @Override
    @Transactional
    public BaseResponse borrowBook(BorrowRequest request) {
        log.info("Borrow request received: {}", request);

        Borrower borrower = borrowerRepository.findById(request.getBorrowerId())
                .orElseThrow(() -> new ResourceNotFoundException("Borrower not found"));

        Book book = bookRepository.findById(request.getBookId())
                .orElseThrow(() -> new ResourceNotFoundException("Book not found"));

        if (borrowTransactionRepository.existsByBookAndReturnedDatetimeIsNull(book)) {
            throw new ValidationException("Book is already borrowed by another borrower.");
        }

        if (borrowTransactionRepository.isBookAlreadyBorrowedBySameUser(borrower, book)) {
            throw new ValidationException("This borrower already borrowed this book and hasn't returned it yet.");
        }

        BorrowTransaction transaction = BorrowTransaction.builder()
                .borrower(borrower)
                .book(book)
                .borrowedDatetime(LocalDateTime.now())
                .createdDatetime(LocalDateTime.now())
                .updatedDatetime(LocalDateTime.now())
                .build();

        borrowTransactionRepository.save(transaction);

        return BaseResponse.builder()
                .status(HttpStatus.OK.value())
                .code(HttpStatus.OK)
                .message("Book borrowed successfully.")
                .result(transaction)
                .build();
    }

    @Override
    @Transactional
    public BaseResponse returnBook(UUID borrowerId, UUID bookId) {
        log.info("Return request: borrower={}, book={}", borrowerId, bookId);

        Borrower borrower = borrowerRepository.findById(borrowerId)
                .orElseThrow(() -> new ResourceNotFoundException("Borrower not found"));

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found"));

        BorrowTransaction transaction = borrowTransactionRepository.findByBookAndReturnedDatetimeIsNull(book)
                .orElseThrow(() -> new ValidationException("This book is not currently borrowed."));

        if (!transaction.getBorrower().getBorrowerId().equals(borrower.getBorrowerId())) {
            throw new ValidationException("This book is borrowed by a different borrower.");
        }

        transaction.setReturnedDatetime(LocalDateTime.now());
        transaction.setUpdatedDatetime(LocalDateTime.now());
        borrowTransactionRepository.save(transaction);

        return BaseResponse.builder()
                .status(HttpStatus.OK.value())
                .code(HttpStatus.OK)
                .message("Book returned successfully.")
                .result(transaction)
                .build();
    }

}
