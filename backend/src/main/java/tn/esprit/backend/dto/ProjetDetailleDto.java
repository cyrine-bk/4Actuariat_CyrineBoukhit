package tn.esprit.backend.dto;

import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;

import java.time.LocalDate;

public record ProjetDetailleDto(Long id, String description, String technologie,
                                Double coutProvisoire, LocalDate dateDebut, IdRef projet) {

    public ProjetDetaille applyTo(ProjetDetaille pd) {
        pd.setDescription(description);
        pd.setTechnologie(technologie);
        pd.setCoutProvisoire(coutProvisoire);
        pd.setDateDebut(dateDebut);
        if (projet != null && projet.id() != null) {
            Projet ref = new Projet();
            ref.setId(projet.id());
            pd.setProjet(ref);
        }
        return pd;
    }
}
