package com.hackathon.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProjectResponse {
    private Integer id;
    private String title;
    private String description;
    private String githubLink;
    private TeamResponse team;
    private LocalDateTime submittedAt;
    private LocalDateTime updatedAt;
}
