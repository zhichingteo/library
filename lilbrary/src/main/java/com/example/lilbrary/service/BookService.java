package com.example.lilbrary.service;

import com.example.lilbrary.model.Book;
import com.example.lilbrary.model.request.BookRequest;
import com.example.lilbrary.model.response.BaseResponse;

import java.util.List;
import java.util.UUID;

public interface BookService {
    BaseResponse getAllBooks(int page, int size, String[] sort, List<String>search);
    BaseResponse getBookById(UUID bookId);
    BaseResponse registerBook(BookRequest book);
    BaseResponse updateBook(UUID bookId, BookRequest updated);
    BaseResponse deleteBook(UUID bookId);
}
