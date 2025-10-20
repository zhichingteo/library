package com.example.lilbrary.service;

import com.example.lilbrary.model.Borrower;
import com.example.lilbrary.model.request.BorrowerRequest;
import com.example.lilbrary.model.response.BaseResponse;
import com.example.lilbrary.model.response.PagingResponse;
import com.example.lilbrary.repository.BorrowerRepository;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class BorrowerServiceImpl implements BorrowerService{
    private final BorrowerRepository borrowerRepository;

    @Override
    public BaseResponse getAllBorrowers(int page, int size, String[] sort, List<String> search) {

        Sort sortOrder = Sort.by(
                sort[0].endsWith(",desc")
                        ? Sort.Order.desc(sort[0].split(",")[0])
                        : Sort.Order.asc(sort[0].split(",")[0])
        );

        Pageable pageable = PageRequest.of(page, size, sortOrder);
        Map<String, String> searchMap = parseSearchParams(search);

        Specification<Borrower> specification = (root, query, cb) -> cb.conjunction();

        if (searchMap.containsKey("name")) {
            specification = specification.and(
                    (root, query, cb) ->
                            cb.like(cb.lower(root.get("name")),
                                    "%" + searchMap.get("name").toLowerCase() + "%")
            );
        }

        if (searchMap.containsKey("email")) {
            specification = specification.and(
                    (root, query, cb) ->
                            cb.like(cb.lower(root.get("email")),
                                    "%" + searchMap.get("email").toLowerCase() + "%")
            );
        }

        if (searchMap.containsKey("phone")) {
            specification = specification.and(
                    (root, query, cb) ->
                            cb.like(cb.lower(root.get("phoneNumber")),
                                    "%" + searchMap.get("phone").toLowerCase() + "%")
            );
        }

        Page<Borrower> borrowers = borrowerRepository.findAll(specification, pageable);

        return BaseResponse.builder()
                .status(HttpStatus.OK.value())
                .code(HttpStatus.OK)
                .message("Borrower list retrieved successfully")
                .result(new PagingResponse(
                        borrowers,
                        borrowers.getTotalPages(),
                        borrowers.getTotalElements(),
                        borrowers.getNumber(),
                        borrowers.getSize()))
                .build();
    }

    @Override
    public BaseResponse getBorrowerById(UUID borrowerId) {

        Borrower borrower = borrowerRepository.findById(borrowerId)
                .orElseThrow(() -> new RuntimeException("Borrower not found"));

        return BaseResponse.builder()
                .status(HttpStatus.OK.value())
                .code(HttpStatus.OK)
                .message("Borrower retrieved successfully")
                .result(borrower)
                .build();
    }

    @Override
    public BaseResponse createBorrower(BorrowerRequest request) {
        Borrower borrower = Borrower.builder()
                .name(request.getName())
                .email(request.getEmail())
                .phoneNumber(request.getPhoneNumber())
                .createdDatetime(LocalDateTime.now())
                .updatedDatetime(LocalDateTime.now())
                .build();

        borrowerRepository.save(borrower);

        return BaseResponse.builder()
                .status(HttpStatus.CREATED.value())
                .code(HttpStatus.CREATED)
                .message("Borrower created successfully")
                .result(borrower)
                .build();
    }

    @Override
    @Transactional
    public BaseResponse updateBorrower(UUID borrowerId, BorrowerRequest request) {
        Borrower borrower = borrowerRepository.findByIdForUpdate(borrowerId)
                .orElseThrow(() -> new RuntimeException("Borrower not found"));

        borrower.setName(request.getName());
        borrower.setEmail(request.getEmail());
        borrower.setPhoneNumber(request.getPhoneNumber());
        borrower.setUpdatedDatetime(LocalDateTime.now());

        borrowerRepository.save(borrower);

        return BaseResponse.builder()
                .status(HttpStatus.OK.value())
                .code(HttpStatus.OK)
                .message("Borrower updated successfully")
                .result(borrower)
                .build();
    }

    @Override
    public BaseResponse deleteBorrower(UUID borrowerId) {
        Borrower borrower = borrowerRepository.findById(borrowerId)
                .orElseThrow(() -> new RuntimeException("Borrower not found"));

        borrowerRepository.delete(borrower);

        return BaseResponse.builder()
                .status(HttpStatus.OK.value())
                .code(HttpStatus.OK)
                .message("Borrower deleted successfully")
                .build();
    }

    private Map<String, String> parseSearchParams(List<String> search) {
        Map<String, String> searchMap = new HashMap<>();
        if (search != null) {
            for (int i = 0; i < search.size() - 1; i += 2) {
                searchMap.put(search.get(i), search.get(i + 1));
            }
        }
        return searchMap;
    }
}
