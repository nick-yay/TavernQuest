package com.tavernquest.controller;

import com.tavernquest.adventurer.Adventurer;
import com.tavernquest.service.AdventurerService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping(("/api/adventurers"))
public class AdventurerController {
    private final AdventurerService adventurerService;

    public AdventurerController(AdventurerService adventurerService){
        this.adventurerService = adventurerService;
    }
    @GetMapping
    public List<Adventurer> getAllAdventurers(){
        return adventurerService.getAdventurers();
    }

    @PostMapping
    public Adventurer postAdventurer(@RequestBody @Valid Adventurer adventurer){
        return adventurerService.createAdventurer(adventurer);
    }

    @GetMapping("/status")
    public String getApiStatus(){
        return "TavernQuest API is running!";
    }

    @GetMapping("/{id}")
    public ResponseEntity<Optional<Adventurer>> getAdventurerById(@PathVariable long id){
        Optional<Adventurer> adventurer = adventurerService.getAdventurerById(id);

        if (adventurer.isEmpty()){
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(adventurer);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Adventurer> updateAdventurer(@PathVariable long id, @RequestBody Adventurer putAdventurer){
        try{
            return ResponseEntity.ok(adventurerService.updateAdventurer(id, putAdventurer));
        }
        catch (IllegalArgumentException e){
            return ResponseEntity.notFound().build();
        }
    }
}
