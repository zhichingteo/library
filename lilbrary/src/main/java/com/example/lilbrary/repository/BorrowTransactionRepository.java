package com.example.lilbrary.repository;

import com.example.lilbrary.model.Book;
import com.example.lilbrary.model.BorrowTransaction;
import com.example.lilbrary.model.Borrower;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.io.Serializable;
import java.util.Optional;
import java.util.UUID;

public interface BorrowTransactionRepository extends JpaRepository<BorrowTransaction, UUID>, JpaSpecificationExecutor<BorrowTransaction>, Serializable {

    boolean existsByBookAndReturnedDatetimeIsNull(Book book);

    Optional<BorrowTransaction> findByBookAndReturnedDatetimeIsNull(Book book);

    @Query("SELECT COUNT(bt) > 0 FROM BorrowTransaction bt WHERE bt.borrower = :borrower AND bt.book = :book AND bt.returnedDatetime IS NULL")
    boolean isBookAlreadyBorrowedBySameUser(Borrower borrower, Book book);
}
