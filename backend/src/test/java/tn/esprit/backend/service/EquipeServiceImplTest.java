package tn.esprit.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.repository.EquipeRepository;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.impl.EquipeServiceImpl;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EquipeServiceImplTest {

    @Mock
    EquipeRepository equipeRepository;
    @Mock
    EntrepriseRepository entrepriseRepository;
    @Mock
    ProjetRepository projetRepository;

    @InjectMocks
    EquipeServiceImpl equipeService;

    private Equipe equipe(Long id, String nom) {
        Equipe e = new Equipe();
        e.setId(id);
        e.setNom(nom);
        e.setSpecialite("Backend");
        return e;
    }

    @Test
    void addEtUpdateEquipe() {
        Equipe e = equipe(1L, "Alpha");
        when(equipeRepository.save(e)).thenReturn(e);

        assertEquals("Alpha", equipeService.addEquipe(e).getNom());
        assertEquals("Alpha", equipeService.updateEquipe(e).getNom());
        verify(equipeRepository, times(2)).save(e);
    }

    @Test
    void deleteEquipe() {
        equipeService.deleteEquipe(5L);
        verify(equipeRepository).deleteById(5L);
    }

    @Test
    void getEquipeById() {
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe(1L, "Alpha")));
        when(equipeRepository.findById(2L)).thenReturn(Optional.empty());

        assertEquals("Alpha", equipeService.getEquipeById(1L).getNom());
        assertNull(equipeService.getEquipeById(2L));
    }

    @Test
    void getAllEquipesEtParEntreprise() {
        when(equipeRepository.findAll()).thenReturn(List.of(equipe(1L, "A"), equipe(2L, "B")));
        when(equipeRepository.findByEntrepriseId(10L)).thenReturn(List.of(equipe(1L, "A")));

        assertEquals(2, equipeService.getAllEquipes().size());
        assertEquals(1, equipeService.getEquipesByEntreprise(10L).size());
    }

    @Test
    void assignEquipeToEntreprise() {
        Equipe e = equipe(1L, "Alpha");
        Entreprise ent = new Entreprise();
        ent.setId(10L);
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(e));
        when(entrepriseRepository.findById(10L)).thenReturn(Optional.of(ent));
        when(equipeRepository.save(any(Equipe.class))).thenAnswer(inv -> inv.getArgument(0));

        Equipe result = equipeService.assignEquipeToEntreprise(1L, 10L);

        assertEquals(10L, result.getEntreprise().getId());
    }

    @Test
    void assignEquipeToProjet() {
        Equipe e = equipe(1L, "Alpha");
        Projet p = new Projet();
        p.setId(7L);
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(e));
        when(projetRepository.findById(7L)).thenReturn(Optional.of(p));
        when(equipeRepository.save(any(Equipe.class))).thenAnswer(inv -> inv.getArgument(0));

        Equipe result = equipeService.assignEquipeToProjet(1L, 7L);

        assertTrue(result.getProjets().contains(p));
    }
}
