package com.example.lilbrary.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Entity
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Borrower {
    @Id
    @Column(name = "borrower_id", nullable = false)
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID borrowerId;

    @NotBlank
    @Column(name = "borrower_name", nullable = false)
    private String name;

    @NotBlank
    @Column(name = "borrower_email", nullable = false)
    private String email;

    @Column(name = "phone_number", nullable = false)
    private String phoneNumber;

    @Column(name = "created_datetime", nullable = false, updatable = false)
    private LocalDateTime createdDatetime;

    @Column(name = "updated_datetime", nullable = false)
    private LocalDateTime updatedDatetime;

    @OneToMany(mappedBy = "borrower", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BorrowTransaction> borrowTransactions;

}
