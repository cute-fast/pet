package com.petmanagement.repository.jpa;

import com.petmanagement.entity.Pet;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

interface JpaPetRepository extends JpaRepository<Pet, Long> {

    List<Pet> findBySpeciesIgnoreCase(String species);

    Page<Pet> findBySpeciesIgnoreCase(String species, Pageable pageable);
}
