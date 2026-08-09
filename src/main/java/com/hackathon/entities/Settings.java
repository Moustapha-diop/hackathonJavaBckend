package com.hackathon.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Ligne unique (id=1) stockant l'etat global du hackathon :
 * les resultats/classement ne sont visibles par les participants
 * qu'une fois publies par l'administrateur.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Settings {

    @Id
    private Integer id = 1;

    private boolean resultsPublished = false;
}
