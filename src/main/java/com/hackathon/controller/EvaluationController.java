package com.hackathon.controller;

import com.hackathon.Service.EvaluationService;
import com.hackathon.dto.EvaluationRequest;
import com.hackathon.dto.EvaluationResponse;
import com.hackathon.dto.ProjectResponse;
import com.hackathon.security.SecurityUtils;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Endpoints reserves au jury (voir SecurityConfig : /api/jury/** -> ROLE_JURY ou ROLE_ADMIN).
 */
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@Tag(name = "Jury")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/jury")
public class EvaluationController {

    @Autowired
    private EvaluationService evaluationService;

    @GetMapping("/projects")
    public ResponseEntity<List<ProjectResponse>> getProjectsToEvaluate() {
        return ResponseEntity.ok(evaluationService.getProjectsToEvaluate());
    }

    @PostMapping("/evaluations")
    public ResponseEntity<EvaluationResponse> evaluate(@Valid @RequestBody EvaluationRequest request) {
        String juryUsername = SecurityUtils.getCurrentUsername();
        EvaluationResponse evaluation = evaluationService.evaluate(request, juryUsername);
        return ResponseEntity.ok(evaluation);
    }

    @GetMapping("/projects/{id}/evaluations")
    public ResponseEntity<List<EvaluationResponse>> getEvaluationsForProject(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(evaluationService.getEvaluationsForProject(id));
    }
}
