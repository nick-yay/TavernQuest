package com.tavernquest.controller;

import com.tavernquest.adventurer.Adventurer;
import com.tavernquest.service.AdventurerService;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
    public ResponseEntity<Adventurer> postAdventurer(@RequestBody @Valid Adventurer adventurer){
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(adventurerService.createAdventurer(adventurer));
    }

    @GetMapping("/status")
    public String getApiStatus(){
        return "TavernQuest API is running!";
    }

    @GetMapping("/{id}")
    public ResponseEntity<Adventurer> getAdventurerById(@PathVariable long id){
        return ResponseEntity.ok(adventurerService.getAdventurerById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Adventurer> updateAdventurer(@PathVariable long id, @RequestBody Adventurer putAdventurer){

        return ResponseEntity.ok(adventurerService.updateAdventurer(id, @RequestBody @Valid  putAdventurer));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAdventurer(@PathVariable long id){
        adventurerService.deleteAdventurer(id);

        return ResponseEntity.noContent().build();
    }
}
