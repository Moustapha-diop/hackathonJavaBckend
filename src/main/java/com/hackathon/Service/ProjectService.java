package com.hackathon.Service;

import com.hackathon.Repository.ProjectRepository;
import com.hackathon.dto.ProjectRequest;
import com.hackathon.dto.ProjectResponse;
import com.hackathon.entities.Project;
import com.hackathon.entities.Team;
import com.hackathon.exception.BadRequestException;
import com.hackathon.exception.ForbiddenOperationException;
import com.hackathon.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ProjectService {

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private TeamService teamService;

    // Bonus cahier des charges : deadline de soumission (optionnelle).
    // Format ISO ex: 2026-08-20T23:59:00. Laisser vide = pas de deadline.
    @Value("${hackathon.submission.deadline:}")
    private String deadlineStr;

    @Transactional
    public ProjectResponse submitProject(ProjectRequest request, Integer teamId, String username) {
        checkDeadline();

        if (!teamService.isMemberOfTeam(username, teamId)) {
            throw new ForbiddenOperationException("Vous devez etre membre de l'equipe pour soumettre un projet");
        }

        Team team = teamService.getMyTeam(username);
        if (!team.getId().equals(teamId)) {
            throw new ForbiddenOperationException("Vous ne pouvez soumettre un projet que pour votre propre equipe");
        }

        if (projectRepository.findByTeamId(teamId).isPresent()) {
            throw new BadRequestException("Cette equipe a deja soumis un projet. Utilisez la modification.");
        }

        Project project = new Project();
        project.setTitle(request.getTitle());
        project.setDescription(request.getDescription());
        project.setGithubLink(request.getGithubLink());
        project.setTeam(team);

        return toResponse(projectRepository.save(project));
    }

    @Transactional
    public ProjectResponse updateProject(Integer projectId, ProjectRequest request, String username) {
        checkDeadline();

        Project project = getProject(projectId);
        Integer teamId = project.getTeam().getId();

        if (!teamService.isMemberOfTeam(username, teamId)) {
            throw new ForbiddenOperationException("Seuls les membres de l'equipe peuvent modifier ce projet");
        }

        project.setTitle(request.getTitle());
        project.setDescription(request.getDescription());
        project.setGithubLink(request.getGithubLink());

        return toResponse(projectRepository.save(project));
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(this::toResponse)
                .collect(java.util.stream.Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(Integer projectId) {
        return toResponse(getProject(projectId));
    }

    /**
     * Recupere l'entite Project (usage interne uniquement, p.ex. EvaluationService
     * qui a besoin de l'entite pour lier une Evaluation). Ne jamais renvoyer
     * directement cette entite depuis un controller : cela provoque une
     * LazyInitializationException (pas de session ouverte lors de la
     * serialisation JSON, cf. TeamMember.user en FetchType.LAZY) et expose
     * des champs qui ne correspondent pas au contrat attendu par le frontend
     * (voir ProjectResponse / TeamResponse).
     */
    @Transactional(readOnly = true)
    public Project getProject(Integer projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Projet introuvable : " + projectId));
    }

    /**
     * Mapping Project (entite) -> ProjectResponse (DTO), effectue a l'interieur
     * d'une transaction pour que les associations LAZY (TeamMember.user) soient
     * initialisees pendant que la session Hibernate est encore ouverte.
     */
    private ProjectResponse toResponse(Project project) {
        return new ProjectResponse(
                project.getId(),
                project.getTitle(),
                project.getDescription(),
                project.getGithubLink(),
                teamService.toResponse(project.getTeam()),
                project.getSubmittedAt(),
                project.getUpdatedAt()
        );
    }

    public void deleteProject(Integer projectId) {
        if (!projectRepository.existsById(projectId)) {
            throw new ResourceNotFoundException("Projet introuvable : " + projectId);
        }
        projectRepository.deleteById(projectId);
    }

    private void checkDeadline() {
        if (deadlineStr == null || deadlineStr.isBlank()) {
            return; // pas de deadline configuree
        }
        LocalDateTime deadline = LocalDateTime.parse(deadlineStr);
        if (LocalDateTime.now().isAfter(deadline)) {
            throw new ForbiddenOperationException("La deadline de soumission des projets est depassee");
        }
    }
}
