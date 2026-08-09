package com.hackathon.Repository;

import com.hackathon.entities.Evaluation;
import com.hackathon.entities.Project;
import com.hackathon.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EvaluationRepository extends JpaRepository<Evaluation, Integer> {
    List<Evaluation> findByProject(Project project);
    Optional<Evaluation> findByProjectAndJury(Project project, User jury);
}
