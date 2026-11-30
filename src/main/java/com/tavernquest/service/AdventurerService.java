package com.tavernquest.service;

import com.tavernquest.adventurer.Adventurer;
import com.tavernquest.exception.AdventurerNotFoundException;
import com.tavernquest.repository.AdventurerRepository;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class AdventurerService {
    private final AdventurerRepository adventurerRepository;

    public AdventurerService(AdventurerRepository adventurerRepository){
        this.adventurerRepository = adventurerRepository;
    } 

    private final List<Adventurer> adventurers = new ArrayList<>();
    private long id = 1L;

    public Adventurer createAdventurer(Adventurer adventurer) {
        
        return adventurerRepository.save(adventurer);
    }

    public List<Adventurer> getAdventurers() {
        return adventurerRepository.findAll();
    }

    public Adventurer getAdventurerById(long id) {
        return adventurerRepository.findById(id)
                .orElseThrow(() -> new AdventurerNotFoundException(
                    "Adventurer not found with id: "+id
                ));
    }

    public Adventurer updateAdventurer(long id, Adventurer putAdventurer){
        Adventurer adventurer = getAdventurerById(id);
        
        adventurer.setName(putAdventurer.getName());
        adventurer.setAdvClass(putAdventurer.getAdvClass());

        return adventurerRepository.save(adventurer);
    }

    public void deleteAdventurer(long id){
        adventurerRepository.delete(getAdventurerById(id));
    }
}
