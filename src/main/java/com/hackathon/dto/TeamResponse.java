package com.hackathon.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TeamResponse {
    private Integer id;
    private String name;
    private String createdBy;
    private List<TeamMemberResponse> members;
    private boolean hasProject;
}
