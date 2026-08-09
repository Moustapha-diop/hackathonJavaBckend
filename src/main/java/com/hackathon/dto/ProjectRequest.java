package com.hackathon.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ProjectRequest {

    @NotBlank(message = "Le titre du projet est obligatoire")
    private String title;

    private String description;

    private String githubLink;
}
