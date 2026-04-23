package com.petmanagement.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.petmanagement.dto.PetRequest;
import com.petmanagement.dto.PetResponse;
import com.petmanagement.exception.PetNotFoundException;
import com.petmanagement.service.PetService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PetController.class)
class PetControllerTest {

    private static final String BASE_URL = "/api/pets";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PetService petService;

    @Autowired
    private ObjectMapper objectMapper;

    private String toJson(Object obj) throws Exception {
        return objectMapper.writeValueAsString(obj);
    }

    @Nested
    @DisplayName("POST /api/pets")
    class CreatePet {

        @Test
        void shouldReturn201WhenValid() throws Exception {
            var request = new PetRequest("Buddy", "Dog", 3, "Alice");
            var response = new PetResponse(1L, "Buddy", "Dog", 3, "Alice");
            when(petService.create(any(PetRequest.class))).thenReturn(response);

            mockMvc.perform(post(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id", is(1)))
                    .andExpect(jsonPath("$.name", is("Buddy")));
        }

        @Test
        void shouldReturn400WhenNameMissing() throws Exception {
            mockMvc.perform(post(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(new PetRequest(null, "Dog", 3, "Alice"))))
                    .andExpect(status().isBadRequest());
        }

        @Test
        void shouldReturn400WhenSpeciesMissing() throws Exception {
            mockMvc.perform(post(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(new PetRequest("Buddy", null, 3, "Alice"))))
                    .andExpect(status().isBadRequest());
        }

        @Test
        void shouldReturn400WhenAgeNegative() throws Exception {
            mockMvc.perform(post(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(new PetRequest("Buddy", "Dog", -1, "Alice"))))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("GET /api/pets")
    class GetPets {

        @Test
        void shouldReturnPagedResults() throws Exception {
            var pets = List.of(
                    new PetResponse(1L, "Buddy", "Dog", 3, "Alice"),
                    new PetResponse(2L, "Whiskers", "Cat", 5, "Bob"));
            var page = new PageImpl<>(pets, PageRequest.of(0, 10), 2);
            when(petService.findAll(eq(null), any())).thenReturn(page);

            mockMvc.perform(get(BASE_URL))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content", hasSize(2)))
                    .andExpect(jsonPath("$.totalElements", is(2)));
        }

        @Test
        void shouldFilterBySpecies() throws Exception {
            var dogs = List.of(new PetResponse(1L, "Buddy", "Dog", 3, "Alice"));
            var page = new PageImpl<>(dogs, PageRequest.of(0, 10), 1);
            when(petService.findAll(eq("Dog"), any())).thenReturn(page);

            mockMvc.perform(get(BASE_URL).param("species", "Dog"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content", hasSize(1)))
                    .andExpect(jsonPath("$.content[0].species", is("Dog")));
        }

        @Test
        void shouldSupportPaginationParams() throws Exception {
            var pets = List.of(new PetResponse(3L, "Thumper", "Rabbit", 2, null));
            var page = new PageImpl<>(pets, PageRequest.of(1, 2), 5);
            when(petService.findAll(eq(null), any())).thenReturn(page);

            mockMvc.perform(get(BASE_URL).param("page", "1").param("size", "2"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content", hasSize(1)))
                    .andExpect(jsonPath("$.totalElements", is(5)))
                    .andExpect(jsonPath("$.totalPages", is(3)));
        }

        @Test
        void shouldReturnSinglePetById() throws Exception {
            var response = new PetResponse(1L, "Buddy", "Dog", 3, "Alice");
            when(petService.findById(1L)).thenReturn(response);

            mockMvc.perform(get(BASE_URL + "/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.name", is("Buddy")));
        }

        @Test
        void shouldReturn404WhenPetNotFound() throws Exception {
            when(petService.findById(99L)).thenThrow(new PetNotFoundException(99L));

            mockMvc.perform(get(BASE_URL + "/99"))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("PUT /api/pets/{id}")
    class UpdatePet {

        @Test
        void shouldReturn200WhenValid() throws Exception {
            var request = new PetRequest("Buddy Jr", "Dog", 4, "Charlie");
            var response = new PetResponse(1L, "Buddy Jr", "Dog", 4, "Charlie");
            when(petService.update(eq(1L), any(PetRequest.class))).thenReturn(response);

            mockMvc.perform(put(BASE_URL + "/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.name", is("Buddy Jr")));
        }

        @Test
        void shouldReturn404WhenNotFound() throws Exception {
            when(petService.update(eq(99L), any(PetRequest.class)))
                    .thenThrow(new PetNotFoundException(99L));

            mockMvc.perform(put(BASE_URL + "/99")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(new PetRequest("X", "Dog", 1, null))))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("DELETE /api/pets/{id}")
    class DeletePet {

        @Test
        void shouldReturn204() throws Exception {
            mockMvc.perform(delete(BASE_URL + "/1"))
                    .andExpect(status().isNoContent());
        }

        @Test
        void shouldReturn404WhenNotFound() throws Exception {
            doThrow(new PetNotFoundException(99L)).when(petService).delete(99L);

            mockMvc.perform(delete(BASE_URL + "/99"))
                    .andExpect(status().isNotFound());
        }
    }
}
