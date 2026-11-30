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
        adventurer.setId(id++);
        adventurers.add(adventurer);
        return adventurer;
    }

    public List<Adventurer> getAdventurers() {
        return adventurers;
    }

    public Adventurer getAdventurerById(long id) {
        return adventurers.stream()
                .filter(a -> a.getId() == id)
                .findFirst()
                .orElseThrow(() -> new AdventurerNotFoundException("Adventurer not found with id: "+id));
    }

    public Adventurer updateAdventurer(long id, Adventurer putAdventurer){
        Adventurer adventurer = getAdventurerById(id);
        
        adventurer.setName(putAdventurer.getName());
        adventurer.setAdvClass(putAdventurer.getAdvClass());

        return putAdventurer;
    }

    public void deleteAdventurer(long id){
        Adventurer adventurer = getAdventurerById(id);

        adventurers.remove(adventurer);
    }
}
