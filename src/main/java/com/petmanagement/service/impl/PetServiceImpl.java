package com.petmanagement.service.impl;

import com.petmanagement.dto.PetRequest;
import com.petmanagement.dto.PetResponse;
import com.petmanagement.entity.Pet;
import com.petmanagement.exception.PetNotFoundException;
import com.petmanagement.mapper.PetMapper;
import com.petmanagement.repository.PetRepository;
import com.petmanagement.service.PetService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class PetServiceImpl implements PetService {

    private static final Logger log = LoggerFactory.getLogger(PetServiceImpl.class);

    private final PetRepository petRepository;
    private final PetMapper petMapper;

    public PetServiceImpl(PetRepository petRepository, PetMapper petMapper) {
        this.petRepository = petRepository;
        this.petMapper = petMapper;
    }

    @Override
    public PetResponse create(PetRequest request) {
        Pet pet = petMapper.toEntity(request);
        Pet saved = petRepository.save(pet);
        log.info("Created pet: {}", saved);
        return petMapper.toResponse(saved);
    }

    @Override
    public PetResponse findById(Long id) {
        Pet pet = petRepository.findById(id)
                .orElseThrow(() -> new PetNotFoundException(id));
        return petMapper.toResponse(pet);
    }

    @Override
    public Page<PetResponse> findAll(String species, Pageable pageable) {
        Page<Pet> page = (species != null && !species.isBlank())
                ? petRepository.findBySpecies(species, pageable)
                : petRepository.findAll(pageable);

        return page.map(petMapper::toResponse);
    }

    @Override
    public PetResponse update(Long id, PetRequest request) {
        Pet pet = petRepository.findById(id)
                .orElseThrow(() -> new PetNotFoundException(id));

        petMapper.updateEntity(pet, request);
        Pet updated = petRepository.save(pet);
        log.info("Updated pet: {}", updated);
        return petMapper.toResponse(updated);
    }

    @Override
    public void delete(Long id) {
        if (!petRepository.existsById(id)) {
            throw new PetNotFoundException(id);
        }
        petRepository.deleteById(id);
        log.info("Deleted pet with id={}", id);
    }
}
