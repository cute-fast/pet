package com.petmanagement.service;

import com.petmanagement.dto.PetRequest;
import com.petmanagement.dto.PetResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PetService {

    PetResponse create(PetRequest request);

    PetResponse findById(Long id);

    Page<PetResponse> findAll(String species, Pageable pageable);

    PetResponse update(Long id, PetRequest request);

    void delete(Long id);
}
