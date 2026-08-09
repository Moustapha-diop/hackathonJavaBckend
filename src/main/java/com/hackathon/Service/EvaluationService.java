package com.hackathon.Service;

import com.hackathon.Repository.EvaluationRepository;
import com.hackathon.Repository.UserRepository;
import com.hackathon.dto.EvaluationRequest;
import com.hackathon.dto.EvaluationResponse;
import com.hackathon.dto.ProjectResponse;
import com.hackathon.entities.Evaluation;
import com.hackathon.entities.Project;
import com.hackathon.entities.User;
import com.hackathon.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EvaluationService {

    @Autowired
    private EvaluationRepository evaluationRepository;

    @Autowired
    private ProjectService projectService;

    @Autowired
    private UserRepository userRepository;

    @Transactional
    public EvaluationResponse evaluate(EvaluationRequest request, String juryUsername) {
        User jury = userRepository.findByUsername(juryUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable : " + juryUsername));

        // Entite complete necessaire ici (pas le DTO) pour pouvoir la lier a l'Evaluation.
        Project project = projectService.getProject(request.getProjectId());

        // Le jury peut mettre a jour sa note (une seule evaluation par jury et par projet)
        Evaluation evaluation = evaluationRepository.findByProjectAndJury(project, jury)
                .orElseGet(Evaluation::new);

        evaluation.setProject(project);
        evaluation.setJury(jury);
        evaluation.setInnovationScore(request.getInnovationScore());
        evaluation.setTechnicalScore(request.getTechnicalScore());
        evaluation.setPresentationScore(request.getPresentationScore());
        evaluation.setComment(request.getComment());

        return toResponse(evaluationRepository.save(evaluation));
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectsToEvaluate() {
        return projectService.getAllProjects();
    }

    @Transactional(readOnly = true)
    public List<EvaluationResponse> getEvaluationsForProject(Integer projectId) {
        Project project = projectService.getProject(projectId);
        return evaluationRepository.findByProject(project).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // Evite de serialiser Evaluation.project / Evaluation.jury (LAZY, non initialises
    // hors session -> LazyInitializationException) et n'expose que ce qu'attend le frontend.
    private EvaluationResponse toResponse(Evaluation evaluation) {
        return new EvaluationResponse(
                evaluation.getId(),
                evaluation.getInnovationScore(),
                evaluation.getTechnicalScore(),
                evaluation.getPresentationScore(),
                evaluation.getComment(),
                evaluation.getEvaluatedAt(),
                evaluation.getScore()
        );
    }
}
