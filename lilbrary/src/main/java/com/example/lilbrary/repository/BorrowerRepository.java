package com.example.lilbrary.repository;

import com.example.lilbrary.model.Book;
import com.example.lilbrary.model.Borrower;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.io.Serializable;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BorrowerRepository extends JpaRepository<Borrower, UUID>, JpaSpecificationExecutor<Borrower>, Serializable {

    Optional<Borrower> findByEmail(String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM Borrower b WHERE b.borrowerId = :borrowerId")
    Optional<Borrower> findByIdForUpdate(UUID borrowerId);
}
