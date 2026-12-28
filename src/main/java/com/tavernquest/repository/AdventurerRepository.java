package com.tavernquest.repository;

import com.tavernquest.mission.Mission;
import org.springframework.data.jpa.repository.JpaRepository;

import com.tavernquest.adventurer.Adventurer;

public interface AdventurerRepository extends JpaRepository<Adventurer, Long>{
}
