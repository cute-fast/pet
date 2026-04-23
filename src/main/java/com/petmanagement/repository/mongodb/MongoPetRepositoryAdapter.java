package com.petmanagement.repository.mongodb;

import com.petmanagement.entity.Pet;
import com.petmanagement.repository.PetRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * In-memory implementation simulating a document store (e.g. MongoDB).
 * In a real project this would delegate to MongoTemplate or Spring Data MongoDB.
 */
@Repository
@Profile("mongo")
public class MongoPetRepositoryAdapter implements PetRepository {

    private final Map<Long, Pet> store = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(1);

    @Override
    public Pet save(Pet pet) {
        if (pet.getId() == null) {
            pet.setId(sequence.getAndIncrement());
        }
        store.put(pet.getId(), pet);
        return pet;
    }

    @Override
    public Optional<Pet> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Pet> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public Page<Pet> findAll(Pageable pageable) {
        List<Pet> all = findAll();
        return toPage(all, pageable);
    }

    @Override
    public List<Pet> findBySpecies(String species) {
        return store.values().stream()
                .filter(p -> p.getSpecies().equalsIgnoreCase(species))
                .toList();
    }

    @Override
    public Page<Pet> findBySpecies(String species, Pageable pageable) {
        List<Pet> filtered = findBySpecies(species);
        return toPage(filtered, pageable);
    }

    @Override
    public void deleteById(Long id) {
        store.remove(id);
    }

    @Override
    public boolean existsById(Long id) {
        return store.containsKey(id);
    }

    private Page<Pet> toPage(List<Pet> items, Pageable pageable) {
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), items.size());
        List<Pet> pageContent = (start >= items.size())
                ? List.of()
                : items.subList(start, end);
        return new PageImpl<>(pageContent, pageable, items.size());
    }
}
