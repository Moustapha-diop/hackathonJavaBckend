package com.hackathon.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class EvaluationRequest {

    @NotNull(message = "La note Innovation est obligatoire")
    @DecimalMin(value = "0.0", message = "La note minimale est 0")
    @DecimalMax(value = "20.0", message = "La note maximale est 20")
    private Double innovationScore;

    @NotNull(message = "La note Technique est obligatoire")
    @DecimalMin(value = "0.0")
    @DecimalMax(value = "20.0")
    private Double technicalScore;

    @NotNull(message = "La note Presentation est obligatoire")
    @DecimalMin(value = "0.0")
    @DecimalMax(value = "20.0")
    private Double presentationScore;

    private String comment;

    @NotNull(message = "L'identifiant du projet est obligatoire")
    private Integer projectId;
}
