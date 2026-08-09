package com.hackathon.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class TeamRequest {

    @NotBlank(message = "Le nom de l'equipe est obligatoire")
    private String name;
}
