package tn.esprit.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.repository.ProjetDetailleRepository;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.impl.ProjetDetailleServiceImpl;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjetDetailleServiceImplTest {

    @Mock
    ProjetDetailleRepository projetDetailleRepository;
    @Mock
    ProjetRepository projetRepository;

    @InjectMocks
    ProjetDetailleServiceImpl projetDetailleService;

    private ProjetDetaille pd(Long id) {
        ProjetDetaille pd = new ProjetDetaille();
        pd.setId(id);
        pd.setTechnologie("Spring");
        pd.setCoutProvisoire(1500.0);
        pd.setDateDebut(LocalDate.of(2026, 1, 5));
        return pd;
    }

    @Test
    void addEtUpdate() {
        ProjetDetaille p = pd(1L);
        when(projetDetailleRepository.save(p)).thenReturn(p);

        assertEquals("Spring", projetDetailleService.addProjetDetaille(p).getTechnologie());
        assertEquals(1500.0, projetDetailleService.updateProjetDetaille(p).getCoutProvisoire());
    }

    @Test
    void delete() {
        projetDetailleService.deleteProjetDetaille(4L);
        verify(projetDetailleRepository).deleteById(4L);
    }

    @Test
    void getById() {
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.of(pd(1L)));
        when(projetDetailleRepository.findById(2L)).thenReturn(Optional.empty());

        assertNotNull(projetDetailleService.getProjetDetailleById(1L));
        assertNull(projetDetailleService.getProjetDetailleById(2L));
    }

    @Test
    void getAllEtParProjet() {
        when(projetDetailleRepository.findAll()).thenReturn(List.of(pd(1L), pd(2L)));
        when(projetDetailleRepository.findByProjetId(3L)).thenReturn(List.of(pd(1L)));

        assertEquals(2, projetDetailleService.getAllProjetsDetailles().size());
        assertEquals(1, projetDetailleService.getProjetDetaillesByProjet(3L).size());
    }

    @Test
    void assignProjetDetailleToProjet() {
        Projet projet = new Projet();
        projet.setId(3L);
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.of(pd(1L)));
        when(projetRepository.findById(3L)).thenReturn(Optional.of(projet));
        when(projetDetailleRepository.save(any(ProjetDetaille.class))).thenAnswer(inv -> inv.getArgument(0));

        assertEquals(3L, projetDetailleService.assignProjetDetailleToProjet(1L, 3L).getProjet().getId());
    }
}
