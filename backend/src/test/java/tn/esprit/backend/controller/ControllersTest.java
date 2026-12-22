package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.dto.*;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.service.IEntrepriseService;
import tn.esprit.backend.service.IEquipeService;
import tn.esprit.backend.service.IProjetDetailleService;
import tn.esprit.backend.service.IProjetService;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Les contrôleurs reçoivent des DTO, les transforment en entités et délèguent au service.
 */
@ExtendWith(MockitoExtension.class)
class ControllersTest {

    @Mock IEntrepriseService entrepriseService;
    @Mock IEquipeService equipeService;
    @Mock IProjetService projetService;
    @Mock IProjetDetailleService projetDetailleService;

    @InjectMocks EntrepriseController entrepriseController;
    @InjectMocks EquipeController equipeController;
    @InjectMocks ProjetController projetController;
    @InjectMocks ProjetDetailleController projetDetailleController;

    @Test
    void entrepriseController() {
        when(entrepriseService.addEntreprise(any(Entreprise.class))).thenAnswer(inv -> inv.getArgument(0));
        when(entrepriseService.updateEntreprise(any(Entreprise.class))).thenAnswer(inv -> inv.getArgument(0));
        Entreprise existante = new Entreprise();
        existante.setId(1L);
        when(entrepriseService.getEntrepriseById(1L)).thenReturn(existante);
        when(entrepriseService.getAllEntreprises()).thenReturn(List.of(existante));

        Entreprise ajoutee = entrepriseController.addEntreprise(new EntrepriseDto(null, "Esprit", "Tunis"));
        assertEquals("Esprit", ajoutee.getNom());
        assertEquals("Tunis", ajoutee.getAdresse());

        // modification d'une entreprise existante : on garde le même objet
        Entreprise modifiee = entrepriseController.updateEntreprise(new EntrepriseDto(1L, "Esprit 2", "Ariana"));
        assertSame(existante, modifiee);
        assertEquals("Ariana", modifiee.getAdresse());

        // sans id : un nouvel objet est créé
        assertNull(entrepriseController.updateEntreprise(new EntrepriseDto(null, "X", "Y")).getId());

        assertSame(existante, entrepriseController.getEntrepriseById(1L));
        assertEquals(1, entrepriseController.getAllEntreprises().size());
        entrepriseController.deleteEntreprise(1L);
        verify(entrepriseService).deleteEntreprise(1L);
    }

    @Test
    void equipeController() {
        when(equipeService.addEquipe(any(Equipe.class))).thenAnswer(inv -> inv.getArgument(0));
        when(equipeService.updateEquipe(any(Equipe.class))).thenAnswer(inv -> inv.getArgument(0));
        Equipe existante = new Equipe();
        existante.setId(1L);
        when(equipeService.getEquipeById(1L)).thenReturn(existante);
        when(equipeService.getEquipeById(2L)).thenReturn(null);
        when(equipeService.getAllEquipes()).thenReturn(List.of(existante));
        when(equipeService.getEquipesByEntreprise(2L)).thenReturn(List.of(existante));
        when(equipeService.assignEquipeToEntreprise(1L, 2L)).thenReturn(existante);
        when(equipeService.assignEquipeToProjet(1L, 3L)).thenReturn(existante);

        Equipe ajoutee = equipeController.addEquipe(new EquipeDto(null, "Alpha", "Backend", new IdRef(5L)));
        assertEquals(5L, ajoutee.getEntreprise().getId());

        Equipe sansEntreprise = equipeController.addEquipe(new EquipeDto(null, "Beta", "Front", null));
        assertNull(sansEntreprise.getEntreprise());
        assertNull(equipeController.addEquipe(new EquipeDto(null, "Gamma", "Data", new IdRef(null))).getEntreprise());

        assertSame(existante, equipeController.updateEquipe(new EquipeDto(1L, "Alpha 2", "DevOps", null)));
        assertEquals("DevOps", existante.getSpecialite());
        assertNotNull(equipeController.updateEquipe(new EquipeDto(2L, "Inconnue", "X", null)));
        assertNotNull(equipeController.updateEquipe(new EquipeDto(null, "Sans id", "X", null)));

        assertSame(existante, equipeController.getEquipeById(1L));
        assertEquals(1, equipeController.getAllEquipes().size());
        assertEquals(1, equipeController.getEquipesByEntreprise(2L).size());
        assertSame(existante, equipeController.assignEquipeToEntreprise(1L, 2L));
        assertSame(existante, equipeController.assignEquipeToProjet(1L, 3L));
        equipeController.deleteEquipe(1L);
        verify(equipeService).deleteEquipe(1L);
    }

    @Test
    void projetController() {
        when(projetService.addProjet(any(Projet.class))).thenAnswer(inv -> inv.getArgument(0));
        when(projetService.updateProjet(any(Projet.class))).thenAnswer(inv -> inv.getArgument(0));
        Projet existant = new Projet();
        existant.setId(1L);
        when(projetService.getProjetById(1L)).thenReturn(existant);
        when(projetService.getAllProjets()).thenReturn(List.of(existant));

        assertEquals("DevOps", projetController.addProjet(new ProjetDto(null, "DevOps")).getSujet());
        assertSame(existant, projetController.updateProjet(new ProjetDto(1L, "Kubernetes")));
        assertEquals("Kubernetes", existant.getSujet());
        assertNull(projetController.updateProjet(new ProjetDto(null, "Nouveau")).getId());

        assertSame(existant, projetController.getProjetById(1L));
        assertEquals(1, projetController.getAllProjets().size());
        projetController.deleteProjet(1L);
        verify(projetService).deleteProjet(1L);
    }

    @Test
    void projetDetailleController() {
        when(projetDetailleService.addProjetDetaille(any(ProjetDetaille.class))).thenAnswer(inv -> inv.getArgument(0));
        when(projetDetailleService.updateProjetDetaille(any(ProjetDetaille.class))).thenAnswer(inv -> inv.getArgument(0));
        ProjetDetaille existant = new ProjetDetaille();
        existant.setId(1L);
        when(projetDetailleService.getProjetDetailleById(1L)).thenReturn(existant);
        when(projetDetailleService.getAllProjetsDetailles()).thenReturn(List.of(existant));
        when(projetDetailleService.getProjetDetaillesByProjet(2L)).thenReturn(List.of(existant));
        when(projetDetailleService.assignProjetDetailleToProjet(1L, 2L)).thenReturn(existant);

        LocalDate date = LocalDate.of(2026, 1, 5);
        ProjetDetaille ajoute = projetDetailleController.addProjetDetaille(
                new ProjetDetailleDto(null, "API", "Spring", 1500.0, date, new IdRef(2L)));
        assertEquals(2L, ajoute.getProjet().getId());
        assertEquals(date, ajoute.getDateDebut());
        assertNull(projetDetailleController.addProjetDetaille(
                new ProjetDetailleDto(null, "API", "Spring", 10.0, date, new IdRef(null))).getProjet());

        ProjetDetaille modifie = projetDetailleController.updateProjetDetaille(
                new ProjetDetailleDto(1L, "API v2", "Quarkus", 2000.0, date, null));
        assertSame(existant, modifie);
        assertEquals("Quarkus", modifie.getTechnologie());
        assertNull(projetDetailleController.updateProjetDetaille(
                new ProjetDetailleDto(null, "X", "Y", 1.0, date, null)).getId());

        assertSame(existant, projetDetailleController.getProjetDetailleById(1L));
        assertEquals(1, projetDetailleController.getAllProjetsDetailles().size());
        assertEquals(1, projetDetailleController.getProjetDetaillesByProjet(2L).size());
        assertSame(existant, projetDetailleController.assignProjetDetailleToProjet(1L, 2L));
        projetDetailleController.deleteProjetDetaille(1L);
        verify(projetDetailleService).deleteProjetDetaille(1L);
    }
}
