package com.hackathon.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "evaluations", uniqueConstraints = {
        // Un jury ne note qu'une seule fois un meme projet (il peut modifier sa note)
        @UniqueConstraint(columnNames = {"project_id", "jury_id"})
})
public class Evaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // Criteres definis dans le cahier des charges : Innovation / Technique / Presentation
    @Column(nullable = false)
    private Double innovationScore;

    @Column(nullable = false)
    private Double technicalScore;

    @Column(nullable = false)
    private Double presentationScore;

    @Column(length = 1000)
    private String comment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "jury_id", nullable = false)
    private User jury;

    private LocalDateTime evaluatedAt;

    @PrePersist
    public void prePersist() {
        this.evaluatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        this.evaluatedAt = LocalDateTime.now();
    }

    @Transient
    public double getScore() {
        return (innovationScore + technicalScore + presentationScore) / 3.0;
    }
}
