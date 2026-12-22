package tn.esprit.backend.dto;

import tn.esprit.backend.entity.Entreprise;

/** Données reçues pour créer / modifier une entreprise (on n'expose pas l'entité JPA). */
public record EntrepriseDto(Long id, String nom, String adresse) {

    public Entreprise applyTo(Entreprise entreprise) {
        entreprise.setNom(nom);
        entreprise.setAdresse(adresse);
        return entreprise;
    }
}
