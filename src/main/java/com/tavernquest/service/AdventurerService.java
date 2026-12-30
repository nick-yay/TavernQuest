package com.tavernquest.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.tavernquest.adventurer.Adventurer;
import com.tavernquest.exception.AdventurerNotFoundException;
import com.tavernquest.mission.Mission;
import com.tavernquest.repository.AdventurerRepository;

import jakarta.transaction.Transactional;

@Service
public class AdventurerService {

    private final AdventurerRepository adventurerRepository;

    public AdventurerService(AdventurerRepository adventurerRepository) {
        this.adventurerRepository = adventurerRepository;
    }

    public Adventurer createAdventurer(Adventurer adventurer) {
        return adventurerRepository.save(adventurer);
    }

    public Page<Adventurer> getAdventurers(Pageable pageable) {
        return adventurerRepository.findAll(pageable);
    }

    public Adventurer getAdventurerById(long id) {
        return adventurerRepository.findById(id)
                .orElseThrow(() -> new AdventurerNotFoundException(
                        "Adventurer not found with id: " + id
                ));
    }

    @Transactional
    public Adventurer updateAdventurer(long id, Adventurer putAdventurer) {
        Adventurer adventurer = getAdventurerById(id);

        adventurer.setName(putAdventurer.getName());
        adventurer.setAdvClass(putAdventurer.getAdvClass());

        return adventurer;
    }

    @Transactional
    public void deleteAdventurer(long id) {
        adventurerRepository.delete(getAdventurerById(id));
    }
}