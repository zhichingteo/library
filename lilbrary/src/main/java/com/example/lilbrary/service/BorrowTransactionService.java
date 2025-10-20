package com.example.lilbrary.service;

import com.example.lilbrary.model.request.BorrowRequest;
import com.example.lilbrary.model.response.BaseResponse;

import java.util.UUID;

public interface BorrowTransactionService {
    BaseResponse borrowBook(BorrowRequest request);
    BaseResponse returnBook(UUID borrowerId, UUID bookId);
    BaseResponse listBorrowedBooks();
}
