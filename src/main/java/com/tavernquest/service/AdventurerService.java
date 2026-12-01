package com.tavernquest.service;

import com.tavernquest.adventurer.Adventurer;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class AdventurerService {
    private final List<Adventurer> adventurers = new ArrayList<>();
    private long id = 1L;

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

    public Optional<Adventurer> getAdventurerById(long id) {
        return adventurers.stream()
                .filter(a -> a.getId() == id)
                .findFirst();
    }

    public Adventurer updateAdventurer(long id, Adventurer putAdventurer){
        Optional<Adventurer> adventurer = getAdventurerById(id);
        putAdventurer.setId(id);

        if (adventurer.isEmpty()){
            throw new IllegalArgumentException("Invalid id");
        }

        adventurers.set(adventurers.indexOf(adventurer.get()), putAdventurer);
        return putAdventurer;
    }
}
