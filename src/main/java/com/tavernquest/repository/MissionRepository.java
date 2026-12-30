package com.tavernquest.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.tavernquest.mission.Mission;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface MissionRepository extends JpaRepository<Mission, Long>{
    Page<Mission> findByAdventurer_Id(Long id, Pageable pageable);
    List<Mission> findByAdventurer_Id(Long id);
    Page<Mission> findByCompletedAndAdventurer_Id(Long id, Pageable pageable, Boolean completed);
    Page<Mission> findByCompleted(boolean completed, Pageable pageable);
}
