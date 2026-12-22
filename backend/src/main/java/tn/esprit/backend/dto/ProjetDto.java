package tn.esprit.backend.dto;

import tn.esprit.backend.entity.Projet;

public record ProjetDto(Long id, String sujet) {

    public Projet applyTo(Projet projet) {
        projet.setSujet(sujet);
        return projet;
    }
}
