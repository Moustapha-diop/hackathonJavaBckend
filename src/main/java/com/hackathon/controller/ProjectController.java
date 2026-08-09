package com.hackathon.controller;

import com.hackathon.Service.ProjectService;
import com.hackathon.dto.ProjectRequest;
import com.hackathon.dto.ProjectResponse;
import com.hackathon.security.SecurityUtils;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@Tag(name = "Projets")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    @Autowired
    private ProjectService projectService;

    /**
     * Soumission d'un projet pour l'equipe de l'utilisateur connecte.
     * teamId passe en parametre de requete : POST /api/projects?teamId=3
     */
    @PostMapping
    public ResponseEntity<ProjectResponse> submitProject(@Valid @RequestBody ProjectRequest request,
                                                           @RequestParam("teamId") Integer teamId) {
        String username = SecurityUtils.getCurrentUsername();
        ProjectResponse project = projectService.submitProject(request, teamId, username);
        return ResponseEntity.status(HttpStatus.CREATED).body(project);
    }

    @GetMapping
    public ResponseEntity<List<ProjectResponse>> getAllProjects() {
        return ResponseEntity.ok(projectService.getAllProjects());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponse> getProject(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(projectService.getProjectById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProjectResponse> updateProject(@PathVariable("id") Integer id,
                                                           @Valid @RequestBody ProjectRequest request) {
        String username = SecurityUtils.getCurrentUsername();
        ProjectResponse project = projectService.updateProject(id, request, username);
        return ResponseEntity.ok(project);
    }
}
