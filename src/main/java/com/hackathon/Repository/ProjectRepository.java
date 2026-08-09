package com.hackathon.Repository;

import com.hackathon.entities.Project;
import com.hackathon.entities.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Integer> {
    Optional<Project> findByTeam(Team team);
    Optional<Project> findByTeamId(Integer teamId);
}
