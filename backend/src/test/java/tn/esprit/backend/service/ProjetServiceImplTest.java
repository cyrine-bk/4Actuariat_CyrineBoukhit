package tn.esprit.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.impl.ProjetServiceImpl;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjetServiceImplTest {

    @Mock
    ProjetRepository projetRepository;

    @InjectMocks
    ProjetServiceImpl projetService;

    private Projet projet(Long id, String sujet) {
        Projet p = new Projet();
        p.setId(id);
        p.setSujet(sujet);
        return p;
    }

    @Test
    void addProjet() {
        Projet p = projet(null, "DevOps");
        when(projetRepository.save(p)).thenReturn(projet(1L, "DevOps"));
        assertEquals(1L, projetService.addProjet(p).getId());
    }

    @Test
    void updateProjet() {
        Projet p = projet(1L, "Kubernetes");
        when(projetRepository.save(p)).thenReturn(p);
        assertEquals("Kubernetes", projetService.updateProjet(p).getSujet());
    }

    @Test
    void deleteProjet() {
        projetService.deleteProjet(3L);
        verify(projetRepository).deleteById(3L);
    }

    @Test
    void getProjetById() {
        when(projetRepository.findById(1L)).thenReturn(Optional.of(projet(1L, "DevOps")));
        when(projetRepository.findById(2L)).thenReturn(Optional.empty());

        assertEquals("DevOps", projetService.getProjetById(1L).getSujet());
        assertNull(projetService.getProjetById(2L));
    }

    @Test
    void getAllProjets() {
        when(projetRepository.findAll()).thenReturn(List.of(projet(1L, "A")));
        assertEquals(1, projetService.getAllProjets().size());
    }
}
