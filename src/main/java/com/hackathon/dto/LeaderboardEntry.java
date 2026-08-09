package com.hackathon.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LeaderboardEntry {
    private int rank;
    private Integer teamId;
    private String teamName;
    private Integer projectId;
    private String projectTitle;
    private double averageScore;
    private long numberOfEvaluations;
}
