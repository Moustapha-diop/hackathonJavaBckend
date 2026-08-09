package com.hackathon.controller;

import com.hackathon.Service.LeaderboardService;
import com.hackathon.Service.ProjectService;
import com.hackathon.Service.TeamService;
import com.hackathon.Service.UserService;
import com.hackathon.dto.ProjectResponse;
import com.hackathon.dto.UserResponse;
import com.hackathon.entities.Role;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Endpoints reserves a l'administrateur (voir SecurityConfig : /api/admin/** -> ROLE_ADMIN).
 * Gestion des utilisateurs, des equipes, des projets et publication des resultats.
 */
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@Tag(name = "Administration")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private TeamService teamService;

    @Autowired
    private ProjectService projectService;

    @Autowired
    private LeaderboardService leaderboardService;

    // ---- Utilisateurs ----

    @GetMapping("/users")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @PutMapping("/users/{id}/role")
    public ResponseEntity<UserResponse> updateUserRole(@PathVariable("id") Integer id, @RequestBody Map<String, String> body) {
        Role role = Role.valueOf(body.get("role"));
        return ResponseEntity.ok(userService.updateUserRole(id, role));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable("id") Integer id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    // ---- Equipes ----

    @DeleteMapping("/teams/{id}")
    public ResponseEntity<Void> deleteTeam(@PathVariable("id") Integer id) {
        teamService.deleteTeam(id);
        return ResponseEntity.noContent().build();
    }

    // ---- Projets ----

    @GetMapping("/projects")
    public ResponseEntity<List<ProjectResponse>> getAllProjects() {
        return ResponseEntity.ok(projectService.getAllProjects());
    }

    @DeleteMapping("/projects/{id}")
    public ResponseEntity<Void> deleteProject(@PathVariable("id") Integer id) {
        projectService.deleteProject(id);
        return ResponseEntity.noContent().build();
    }

    // ---- Publication des resultats ----

    @PostMapping("/results/publish")
    public ResponseEntity<Map<String, Boolean>> publishResults() {
        leaderboardService.setPublished(true);
        return ResponseEntity.ok(Map.of("published", true));
    }

    @PostMapping("/results/unpublish")
    public ResponseEntity<Map<String, Boolean>> unpublishResults() {
        leaderboardService.setPublished(false);
        return ResponseEntity.ok(Map.of("published", false));
    }

    @GetMapping("/results/status")
    public ResponseEntity<Map<String, Boolean>> resultsStatus() {
        return ResponseEntity.ok(Map.of("published", leaderboardService.arePublished()));
    }
}
