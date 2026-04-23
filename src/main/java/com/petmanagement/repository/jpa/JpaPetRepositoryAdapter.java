package com.petmanagement.repository.jpa;

import com.petmanagement.entity.Pet;
import com.petmanagement.repository.PetRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@Profile("jpa")
public class JpaPetRepositoryAdapter implements PetRepository {

    private final JpaPetRepository jpaRepository;

    public JpaPetRepositoryAdapter(JpaPetRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Pet save(Pet pet) {
        return jpaRepository.save(pet);
    }

    @Override
    public Optional<Pet> findById(Long id) {
        return jpaRepository.findById(id);
    }

    @Override
    public List<Pet> findAll() {
        return jpaRepository.findAll();
    }

    @Override
    public Page<Pet> findAll(Pageable pageable) {
        return jpaRepository.findAll(pageable);
    }

    @Override
    public List<Pet> findBySpecies(String species) {
        return jpaRepository.findBySpeciesIgnoreCase(species);
    }

    @Override
    public Page<Pet> findBySpecies(String species, Pageable pageable) {
        return jpaRepository.findBySpeciesIgnoreCase(species, pageable);
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return jpaRepository.existsById(id);
    }
}
