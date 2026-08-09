package com.hackathon.controller;

import com.hackathon.Service.TeamService;
import com.hackathon.dto.TeamMemberResponse;
import com.hackathon.dto.TeamRequest;
import com.hackathon.dto.TeamResponse;
import com.hackathon.entities.Team;
import com.hackathon.security.SecurityUtils;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@Tag(name = "Equipes")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/teams")
public class TeamController {

    @Autowired
    private TeamService teamService;

    @PostMapping
    public ResponseEntity<TeamResponse> createTeam(@Valid @RequestBody TeamRequest request) {
        String username = SecurityUtils.getCurrentUsername();
        Team team = teamService.createTeam(request, username);
        return ResponseEntity.status(HttpStatus.CREATED).body(teamService.getTeamById(team.getId()));
    }

    @GetMapping
    public ResponseEntity<List<TeamResponse>> getAllTeams() {
        return ResponseEntity.ok(teamService.getAllTeams());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TeamResponse> getTeam(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(teamService.getTeamById(id));
    }

    @GetMapping("/{id}/members")
    public ResponseEntity<List<TeamMemberResponse>> getTeamMembers(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(teamService.getTeamMembers(id));
    }

    @PostMapping("/{id}/join")
    public ResponseEntity<TeamResponse> joinTeam(@PathVariable("id") Integer id) {
        String username = SecurityUtils.getCurrentUsername();
        Team team = teamService.joinTeam(id, username);
        return ResponseEntity.ok(teamService.getTeamById(team.getId()));
    }

    @PostMapping("/{id}/leave")
    public ResponseEntity<Void> leaveTeam(@PathVariable("id") Integer id) {
        String username = SecurityUtils.getCurrentUsername();
        teamService.leaveTeam(id, username);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public ResponseEntity<TeamResponse> getMyTeam() {
        String username = SecurityUtils.getCurrentUsername();
        Team team = teamService.getMyTeam(username);
        return ResponseEntity.ok(teamService.getTeamById(team.getId()));
    }
}
