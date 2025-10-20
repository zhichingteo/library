package com.example.lilbrary.service;

import com.example.lilbrary.exception.ResourceNotFoundException;
import com.example.lilbrary.exception.ValidationException;
import com.example.lilbrary.model.Book;
import com.example.lilbrary.model.request.BookRequest;
import com.example.lilbrary.model.response.BaseResponse;
import com.example.lilbrary.model.response.PagingResponse;
import com.example.lilbrary.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookServiceImpl implements BookService{
    private final BookRepository bookRepository;

    @Override
    public BaseResponse getAllBooks(int page, int size, String[] sort, List<String>search) {
        Sort sortOrder = Sort.by(
                sort[0].endsWith(",desc")
                        ? Sort.Order.desc(sort[0].split(",")[0])
                        : Sort.Order.asc(sort[0].split(",")[0])
        );

        Pageable pageable = PageRequest.of(page, size, sortOrder);

        // Convert search list into key-value pairs
        Map<String, String> searchMap = parseSearchParams(search);

        // Build dynamic specification
        Specification<Book> specification = (root, query, cb) -> cb.conjunction();
        if (searchMap.containsKey("isbn")) {
            specification = specification.and(
                    (root, query, cb) -> cb.like(cb.lower(root.get("isbn")), "%" + searchMap.get("isbn").toLowerCase() + "%")
            );
        }

        if (searchMap.containsKey("author")) {
            specification = specification.and(
                    (root, query, cb) -> cb.like(cb.lower(root.get("author")), "%" + searchMap.get("author").toLowerCase() + "%")
            );
        }

        if (searchMap.containsKey("title")) {
            specification = specification.and(
                    (root, query, cb) -> cb.like(cb.lower(root.get("title")), "%" + searchMap.get("title").toLowerCase() + "%")
            );
        }

        Page<Book> books = (specification == null)
                ? bookRepository.findAll(pageable)
                : bookRepository.findAll(specification, pageable);
        return BaseResponse.builder()
                .status(HttpStatus.OK.value())
                .code(HttpStatus.OK)
                .message("Your request for all customers has been completed")
                .result(new PagingResponse(books,
                        books.getTotalPages(),
                        books.getTotalElements(),
                        books.getNumber(),
                        books.getSize()))
                .build();
    }

    @Override
    public BaseResponse getBookById(UUID bookId) {
        Book result = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found"));
        return BaseResponse.builder()
                .status(HttpStatus.OK.value())
                .code(HttpStatus.OK)
                .message("Your request for all customers has been completed")
                .result(result)
                .build();
    }

    @Override
    public BaseResponse registerBook(BookRequest book) {
        LocalDateTime now;
        validateBook(book);

        Optional<Book> existingIsbn = bookRepository.findFirstByIsbn(book.getIsbn());
        if (existingIsbn.isPresent()) {
            Book e = existingIsbn.get();
            if (!e.getTitle().equalsIgnoreCase(book.getTitle()) ||
                    !e.getAuthor().equalsIgnoreCase(book.getAuthor())) {
                throw new ValidationException("Books with the same ISBN must have the same title and author.");
            }
        }

        Book newBook = Book.builder()
                .isbn(book.getIsbn())
                .title(book.getTitle())
                .author(book.getAuthor())
                .createdDatetime(LocalDateTime.now())
                .updatedDatetime(LocalDateTime.now())
                .build();

        bookRepository.save(newBook);
        return BaseResponse.builder()
                .status(HttpStatus.OK.value())
                .code(HttpStatus.OK)
                .message("New book created")
                .result(newBook)
                .build();
    }

    @Override
    @Transactional
    public BaseResponse updateBook(UUID bookId, BookRequest updated) {
        validateBook(updated);

        Book existing = bookRepository.findByIdForUpdate(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found for " + bookId));

        Optional<Book> isbnOwner = bookRepository.findFirstByIsbn(updated.getIsbn());
        if (isbnOwner.isPresent() && !isbnOwner.get().getBookId().equals(bookId)) {
            Book owner = isbnOwner.get();
            if (!owner.getTitle().equalsIgnoreCase(updated.getTitle()) ||
                    !owner.getAuthor().equalsIgnoreCase(updated.getAuthor())) {
                throw new ValidationException("Cannot set ISBN that conflicts with existing ISBN's title/author.");
            }
        }

        existing.setIsbn(updated.getIsbn());
        existing.setTitle(updated.getTitle());
        existing.setAuthor(updated.getAuthor());
        existing.setUpdatedDatetime(LocalDateTime.now());
        bookRepository.save(existing);
        return BaseResponse.builder()
                .status(HttpStatus.OK.value())
                .code(HttpStatus.OK)
                .message("Book has been updated")
                .result(existing)
                .build();
    }

    public BaseResponse deleteBook(UUID bookId) {
        bookRepository.deleteById(bookId);
        return BaseResponse.builder()
                .status(HttpStatus.OK.value())
                .code(HttpStatus.OK)
                .message("Book has been deleted")
                .build();
    }

    private void validateBook(BookRequest b) {
        if (b.getIsbn() == null || b.getIsbn().isBlank()) throw new ValidationException("isbn required");
        if (b.getTitle() == null || b.getTitle().isBlank()) throw new ValidationException("title required");
        if (b.getAuthor() == null || b.getAuthor().isBlank()) throw new ValidationException("author required");
    }

    private Map<String, String> parseSearchParams(List<String> search) {
        Map<String, String> map = new HashMap<>();
        if (search == null || search.isEmpty()) return map;

        for (int i = 0; i < search.size() - 1; i += 2) {
            String key = search.get(i);
            String value = search.get(i + 1);
            map.put(key, value);
        }
        return map;
    }
}
