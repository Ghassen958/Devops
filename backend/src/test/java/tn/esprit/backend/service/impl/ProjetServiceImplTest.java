package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.ProjetRepository;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjetServiceImplTest {

    @Mock
    private ProjetRepository projetRepository;

    @InjectMocks
    private ProjetServiceImpl projetService;

    @Test
    void addProjetShouldSaveAndReturnEntity() {
        Projet input = Projet.builder().sujet("DevOps").build();
        Projet saved = Projet.builder().id(1L).sujet("DevOps").build();
        when(projetRepository.save(input)).thenReturn(saved);

        Projet result = projetService.addProjet(input);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("DevOps", result.getSujet());
        verify(projetRepository).save(input);
    }

    @Test
    void updateProjetShouldSaveAndReturnEntity() {
        Projet input = Projet.builder().id(1L).sujet("CI/CD").build();
        when(projetRepository.save(input)).thenReturn(input);

        Projet result = projetService.updateProjet(input);

        assertEquals("CI/CD", result.getSujet());
        verify(projetRepository).save(input);
    }

    @Test
    void deleteProjetShouldInvokeDeleteById() {
        projetService.deleteProjet(1L);

        verify(projetRepository).deleteById(1L);
    }

    @Test
    void getProjetByIdShouldReturnEntityWhenFoundAndNullWhenMissing() {
        Projet projet = Projet.builder().id(1L).sujet("DevOps").build();
        when(projetRepository.findById(1L)).thenReturn(Optional.of(projet));
        when(projetRepository.findById(99L)).thenReturn(Optional.empty());

        assertEquals(projet, projetService.getProjetById(1L));
        assertNull(projetService.getProjetById(99L));
    }

    @Test
    void getAllProjetsShouldReturnListAndHandleEmptyList() {
        Projet projet = Projet.builder().id(1L).sujet("DevOps").build();
        when(projetRepository.findAll()).thenReturn(List.of(projet));
        assertEquals(1, projetService.getAllProjets().size());

        when(projetRepository.findAll()).thenReturn(Collections.emptyList());
        assertTrue(projetService.getAllProjets().isEmpty());
    }
}
