package com.tavernquest.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.tavernquest.mission.Mission;

public interface MissionRepository extends JpaRepository<Mission, Long>{

}
