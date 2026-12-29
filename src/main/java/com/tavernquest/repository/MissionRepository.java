package com.tavernquest.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.tavernquest.mission.Mission;

import java.util.List;

public interface MissionRepository extends JpaRepository<Mission, Long>{
    List<Mission> findByAdventurer_Id(Long id);
    List<Mission> findByCompleted(boolean completed);
}
