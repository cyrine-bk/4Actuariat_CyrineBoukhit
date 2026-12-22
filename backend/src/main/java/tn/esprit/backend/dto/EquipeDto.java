package tn.esprit.backend.dto;

import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;

public record EquipeDto(Long id, String nom, String specialite, IdRef entreprise) {

    public Equipe applyTo(Equipe equipe) {
        equipe.setNom(nom);
        equipe.setSpecialite(specialite);
        // on ne change l'entreprise que si le frontend en envoie une
        if (entreprise != null && entreprise.id() != null) {
            Entreprise ref = new Entreprise();
            ref.setId(entreprise.id());
            equipe.setEntreprise(ref);
        }
        return equipe;
    }
}
