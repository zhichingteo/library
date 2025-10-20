package com.example.lilbrary.service;

import com.example.lilbrary.model.request.BorrowerRequest;
import com.example.lilbrary.model.response.BaseResponse;

import java.util.List;
import java.util.UUID;

public interface BorrowerService {
    BaseResponse getAllBorrowers(int page, int size, String[] sort, List<String> search);
    BaseResponse getBorrowerById(UUID borrowerId);
    BaseResponse createBorrower(BorrowerRequest request);
    BaseResponse updateBorrower(UUID borrowerId, BorrowerRequest request);
    BaseResponse deleteBorrower(UUID borrowerId);
}
