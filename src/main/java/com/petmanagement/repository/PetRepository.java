package com.petmanagement.repository;

import com.petmanagement.entity.Pet;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * Persistence-agnostic contract for Pet storage.
 * Implementations can be swapped via Spring profiles (jpa, mongo, etc.).
 */
public interface PetRepository {

    Pet save(Pet pet);

    Optional<Pet> findById(Long id);

    List<Pet> findAll();

    Page<Pet> findAll(Pageable pageable);

    List<Pet> findBySpecies(String species);

    Page<Pet> findBySpecies(String species, Pageable pageable);

    void deleteById(Long id);

    boolean existsById(Long id);
}
