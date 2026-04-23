package com.petmanagement.mapper;

import com.petmanagement.dto.PetRequest;
import com.petmanagement.dto.PetResponse;
import com.petmanagement.entity.Pet;
import org.springframework.stereotype.Component;

@Component
public class PetMapper {

    public Pet toEntity(PetRequest request) {
        return new Pet(
                request.getName(),
                request.getSpecies(),
                request.getAge(),
                request.getOwnerName()
        );
    }

    public PetResponse toResponse(Pet pet) {
        return new PetResponse(
                pet.getId(),
                pet.getName(),
                pet.getSpecies(),
                pet.getAge(),
                pet.getOwnerName()
        );
    }

    public void updateEntity(Pet pet, PetRequest request) {
        pet.setName(request.getName());
        pet.setSpecies(request.getSpecies());
        pet.setAge(request.getAge());
        pet.setOwnerName(request.getOwnerName());
    }
}
