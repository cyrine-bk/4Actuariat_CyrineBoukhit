package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.service.IEntrepriseService;
import tn.esprit.backend.service.IEquipeService;
import tn.esprit.backend.service.IProjetDetailleService;
import tn.esprit.backend.service.IProjetService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Les contrôleurs ne font que déléguer au service :
 * on vérifie que chaque endpoint appelle la bonne méthode et renvoie son résultat.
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
        Entreprise e = new Entreprise();
        when(entrepriseService.addEntreprise(e)).thenReturn(e);
        when(entrepriseService.updateEntreprise(e)).thenReturn(e);
        when(entrepriseService.getEntrepriseById(1L)).thenReturn(e);
        when(entrepriseService.getAllEntreprises()).thenReturn(List.of(e));

        assertSame(e, entrepriseController.addEntreprise(e));
        assertSame(e, entrepriseController.updateEntreprise(e));
        assertSame(e, entrepriseController.getEntrepriseById(1L));
        assertEquals(1, entrepriseController.getAllEntreprises().size());
        entrepriseController.deleteEntreprise(1L);
        verify(entrepriseService).deleteEntreprise(1L);
    }

    @Test
    void equipeController() {
        Equipe e = new Equipe();
        when(equipeService.addEquipe(e)).thenReturn(e);
        when(equipeService.updateEquipe(e)).thenReturn(e);
        when(equipeService.getEquipeById(1L)).thenReturn(e);
        when(equipeService.getAllEquipes()).thenReturn(List.of(e));
        when(equipeService.getEquipesByEntreprise(2L)).thenReturn(List.of(e));
        when(equipeService.assignEquipeToEntreprise(1L, 2L)).thenReturn(e);
        when(equipeService.assignEquipeToProjet(1L, 3L)).thenReturn(e);

        assertSame(e, equipeController.addEquipe(e));
        assertSame(e, equipeController.updateEquipe(e));
        assertSame(e, equipeController.getEquipeById(1L));
        assertEquals(1, equipeController.getAllEquipes().size());
        assertEquals(1, equipeController.getEquipesByEntreprise(2L).size());
        assertSame(e, equipeController.assignEquipeToEntreprise(1L, 2L));
        assertSame(e, equipeController.assignEquipeToProjet(1L, 3L));
        equipeController.deleteEquipe(1L);
        verify(equipeService).deleteEquipe(1L);
    }

    @Test
    void projetController() {
        Projet p = new Projet();
        when(projetService.addProjet(p)).thenReturn(p);
        when(projetService.updateProjet(p)).thenReturn(p);
        when(projetService.getProjetById(1L)).thenReturn(p);
        when(projetService.getAllProjets()).thenReturn(List.of(p));

        assertSame(p, projetController.addProjet(p));
        assertSame(p, projetController.updateProjet(p));
        assertSame(p, projetController.getProjetById(1L));
        assertEquals(1, projetController.getAllProjets().size());
        projetController.deleteProjet(1L);
        verify(projetService).deleteProjet(1L);
    }

    @Test
    void projetDetailleController() {
        ProjetDetaille pd = new ProjetDetaille();
        when(projetDetailleService.addProjetDetaille(pd)).thenReturn(pd);
        when(projetDetailleService.updateProjetDetaille(pd)).thenReturn(pd);
        when(projetDetailleService.getProjetDetailleById(1L)).thenReturn(pd);
        when(projetDetailleService.getAllProjetsDetailles()).thenReturn(List.of(pd));
        when(projetDetailleService.getProjetDetaillesByProjet(2L)).thenReturn(List.of(pd));
        when(projetDetailleService.assignProjetDetailleToProjet(1L, 2L)).thenReturn(pd);

        assertSame(pd, projetDetailleController.addProjetDetaille(pd));
        assertSame(pd, projetDetailleController.updateProjetDetaille(pd));
        assertSame(pd, projetDetailleController.getProjetDetailleById(1L));
        assertEquals(1, projetDetailleController.getAllProjetsDetailles().size());
        assertEquals(1, projetDetailleController.getProjetDetaillesByProjet(2L).size());
        assertSame(pd, projetDetailleController.assignProjetDetailleToProjet(1L, 2L));
        projetDetailleController.deleteProjetDetaille(1L);
        verify(projetDetailleService).deleteProjetDetaille(1L);
    }
}
