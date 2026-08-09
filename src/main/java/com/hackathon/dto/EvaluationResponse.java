package com.hackathon.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EvaluationResponse {
    private Integer id;
    private Double innovationScore;
    private Double technicalScore;
    private Double presentationScore;
    private String comment;
    private LocalDateTime evaluatedAt;
    private double score;
}
