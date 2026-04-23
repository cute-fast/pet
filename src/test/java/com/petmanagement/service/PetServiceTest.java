package com.petmanagement.service;

import com.petmanagement.dto.PetRequest;
import com.petmanagement.dto.PetResponse;
import com.petmanagement.entity.Pet;
import com.petmanagement.exception.PetNotFoundException;
import com.petmanagement.mapper.PetMapper;
import com.petmanagement.repository.PetRepository;
import com.petmanagement.service.impl.PetServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PetServiceTest {

    @Mock
    private PetRepository petRepository;

    private final PetMapper petMapper = new PetMapper();

    private PetServiceImpl petService;

    private Pet buddy;
    private PetRequest buddyRequest;
    private final Pageable defaultPage = PageRequest.of(0, 10);

    @BeforeEach
    void setUp() {
        petService = new PetServiceImpl(petRepository, petMapper);

        buddy = new Pet("Buddy", "Dog", 3, "Alice");
        buddy.setId(1L);

        buddyRequest = new PetRequest("Buddy", "Dog", 3, "Alice");
    }

    @Nested
    @DisplayName("create")
    class Create {

        @Test
        void shouldPersistAndReturnNewPet() {
            when(petRepository.save(any(Pet.class))).thenReturn(buddy);

            PetResponse result = petService.create(buddyRequest);

            assertEquals("Buddy", result.getName());
            assertEquals("Dog", result.getSpecies());
            verify(petRepository).save(any(Pet.class));
        }
    }

    @Nested
    @DisplayName("findById")
    class FindById {

        @Test
        void shouldReturnPetWhenFound() {
            when(petRepository.findById(1L)).thenReturn(Optional.of(buddy));

            PetResponse result = petService.findById(1L);

            assertEquals(1L, result.getId());
            assertEquals("Buddy", result.getName());
        }

        @Test
        void shouldThrowWhenNotFound() {
            when(petRepository.findById(99L)).thenReturn(Optional.empty());

            assertThrows(PetNotFoundException.class, () -> petService.findById(99L));
        }
    }

    @Nested
    @DisplayName("findAll")
    class FindAll {

        @Test
        void shouldReturnPagedResultsWhenNoFilter() {
            Pet whiskers = new Pet("Whiskers", "Cat", 2, "Bob");
            whiskers.setId(2L);
            Page<Pet> page = new PageImpl<>(List.of(buddy, whiskers), defaultPage, 2);
            when(petRepository.findAll(defaultPage)).thenReturn(page);

            Page<PetResponse> result = petService.findAll(null, defaultPage);

            assertEquals(2, result.getTotalElements());
            assertEquals(2, result.getContent().size());
        }

        @Test
        void shouldFilterBySpecies() {
            Page<Pet> page = new PageImpl<>(List.of(buddy), defaultPage, 1);
            when(petRepository.findBySpecies("Dog", defaultPage)).thenReturn(page);

            Page<PetResponse> result = petService.findAll("Dog", defaultPage);

            assertEquals(1, result.getTotalElements());
            assertEquals("Dog", result.getContent().get(0).getSpecies());
        }

        @Test
        void shouldReturnEmptyPageWhenNoneFound() {
            Page<Pet> emptyPage = new PageImpl<>(List.of(), defaultPage, 0);
            when(petRepository.findAll(defaultPage)).thenReturn(emptyPage);

            Page<PetResponse> result = petService.findAll(null, defaultPage);

            assertTrue(result.getContent().isEmpty());
        }
    }

    @Nested
    @DisplayName("update")
    class Update {

        @Test
        void shouldUpdateAndReturnPet() {
            PetRequest updateReq = new PetRequest("Buddy Jr", "Dog", 4, "Charlie");
            Pet updated = new Pet("Buddy Jr", "Dog", 4, "Charlie");
            updated.setId(1L);

            when(petRepository.findById(1L)).thenReturn(Optional.of(buddy));
            when(petRepository.save(any(Pet.class))).thenReturn(updated);

            PetResponse result = petService.update(1L, updateReq);

            assertEquals("Buddy Jr", result.getName());
            assertEquals(4, result.getAge());
        }

        @Test
        void shouldThrowWhenUpdatingNonExistent() {
            when(petRepository.findById(99L)).thenReturn(Optional.empty());

            assertThrows(PetNotFoundException.class, () -> petService.update(99L, buddyRequest));
        }
    }

    @Nested
    @DisplayName("delete")
    class Delete {

        @Test
        void shouldDeleteWhenExists() {
            when(petRepository.existsById(1L)).thenReturn(true);

            petService.delete(1L);

            verify(petRepository).deleteById(1L);
        }

        @Test
        void shouldThrowWhenDeletingNonExistent() {
            when(petRepository.existsById(99L)).thenReturn(false);

            assertThrows(PetNotFoundException.class, () -> petService.delete(99L));
            verify(petRepository, never()).deleteById(any());
        }
    }
}
