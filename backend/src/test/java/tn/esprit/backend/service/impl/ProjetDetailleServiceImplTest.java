package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.repository.ProjetDetailleRepository;
import tn.esprit.backend.repository.ProjetRepository;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjetDetailleServiceImplTest {

    @Mock
    private ProjetDetailleRepository projetDetailleRepository;

    @Mock
    private ProjetRepository projetRepository;

    @InjectMocks
    private ProjetDetailleServiceImpl projetDetailleService;

    private ProjetDetaille projetDetaille;
    private Projet projet;

    @BeforeEach
    void setUp() {
        projet = new Projet();
        projet.setId(10L);

        projetDetaille = ProjetDetaille.builder()
                .id(1L)
                .description("Cluster")
                .technologie("Kubernetes")
                .coutProvisoire(1200.0)
                .dateDebut(LocalDate.of(2026, 2, 1))
                .build();
    }

    @Test
    void addProjetDetaille_shouldSaveAndReturnObject() {
        when(projetDetailleRepository.save(projetDetaille))
                .thenReturn(projetDetaille);

        ProjetDetaille result =
                projetDetailleService.addProjetDetaille(projetDetaille);

        assertSame(projetDetaille, result);
        verify(projetDetailleRepository).save(projetDetaille);
    }

    @Test
    void addProjetDetaille_shouldInitializeProjetRelation() {
        projetDetaille.setProjet(projet);

        when(projetDetailleRepository.save(projetDetaille))
                .thenReturn(projetDetaille);

        ProjetDetaille result =
                projetDetailleService.addProjetDetaille(projetDetaille);

        assertSame(projet, result.getProjet());
    }

    @Test
    void addProjetDetaille_shouldHandleNullResult() {
        when(projetDetailleRepository.save(null)).thenReturn(null);

        assertNull(projetDetailleService.addProjetDetaille(null));
    }

    @Test
    void updateProjetDetaille_shouldSaveAndReturnObject() {
        when(projetDetailleRepository.save(projetDetaille))
                .thenReturn(projetDetaille);

        ProjetDetaille result =
                projetDetailleService.updateProjetDetaille(projetDetaille);

        assertSame(projetDetaille, result);
        verify(projetDetailleRepository).save(projetDetaille);
    }

    @Test
    void deleteProjetDetaille_shouldDeleteById() {
        projetDetailleService.deleteProjetDetaille(1L);

        verify(projetDetailleRepository).deleteById(1L);
    }

    @Test
    void getProjetDetailleById_shouldReturnObjectWhenFound() {
        when(projetDetailleRepository.findById(1L))
                .thenReturn(Optional.of(projetDetaille));

        ProjetDetaille result =
                projetDetailleService.getProjetDetailleById(1L);

        assertSame(projetDetaille, result);
    }

    @Test
    void getProjetDetailleById_shouldReturnNullWhenNotFound() {
        when(projetDetailleRepository.findById(1L))
                .thenReturn(Optional.empty());

        ProjetDetaille result =
                projetDetailleService.getProjetDetailleById(1L);

        assertNull(result);
    }

    @Test
    void getProjetDetailleById_shouldInitializeProjetRelation() {
        projetDetaille.setProjet(projet);

        when(projetDetailleRepository.findById(1L))
                .thenReturn(Optional.of(projetDetaille));

        ProjetDetaille result =
                projetDetailleService.getProjetDetailleById(1L);

        assertSame(projet, result.getProjet());
        assertEquals(10L, result.getProjet().getId());
    }

    @Test
    void getAllProjetsDetailles_shouldReturnAllObjects() {
        ProjetDetaille second = new ProjetDetaille();
        second.setId(2L);

        when(projetDetailleRepository.findAll())
                .thenReturn(List.of(projetDetaille, second));

        List<ProjetDetaille> result =
                projetDetailleService.getAllProjetsDetailles();

        assertEquals(2, result.size());
        assertSame(projetDetaille, result.get(0));
        assertSame(second, result.get(1));
    }

    @Test
    void getAllProjetsDetailles_shouldHandleEmptyList() {
        when(projetDetailleRepository.findAll())
                .thenReturn(Collections.emptyList());

        List<ProjetDetaille> result =
                projetDetailleService.getAllProjetsDetailles();

        assertTrue(result.isEmpty());
    }

    @Test
    void getProjetDetaillesByProjet_shouldReturnMatchingObjects() {
        projetDetaille.setProjet(projet);

        when(projetDetailleRepository.findByProjetId(10L))
                .thenReturn(List.of(projetDetaille));

        List<ProjetDetaille> result =
                projetDetailleService.getProjetDetaillesByProjet(10L);

        assertEquals(1, result.size());
        assertSame(projetDetaille, result.get(0));
    }

    @Test
    void getProjetDetaillesByProjet_shouldHandleEmptyList() {
        when(projetDetailleRepository.findByProjetId(10L))
                .thenReturn(Collections.emptyList());

        List<ProjetDetaille> result =
                projetDetailleService.getProjetDetaillesByProjet(10L);

        assertTrue(result.isEmpty());
    }

    @Test
    void assignProjetDetailleToProjet_shouldAssignProjet() {
        when(projetDetailleRepository.findById(1L))
                .thenReturn(Optional.of(projetDetaille));
        when(projetRepository.findById(10L))
                .thenReturn(Optional.of(projet));
        when(projetDetailleRepository.save(projetDetaille))
                .thenReturn(projetDetaille);

        ProjetDetaille result =
                projetDetailleService.assignProjetDetailleToProjet(1L, 10L);

        assertSame(projet, result.getProjet());
        verify(projetDetailleRepository).save(projetDetaille);
    }

    @Test
    void assignProjetDetailleToProjet_shouldThrowWhenDetailNotFound() {
        when(projetDetailleRepository.findById(1L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> projetDetailleService.assignProjetDetailleToProjet(1L, 10L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verifyNoInteractions(projetRepository);
    }

    @Test
    void assignProjetDetailleToProjet_shouldThrowWhenProjetNotFound() {
        when(projetDetailleRepository.findById(1L))
                .thenReturn(Optional.of(projetDetaille));
        when(projetRepository.findById(10L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> projetDetailleService.assignProjetDetailleToProjet(1L, 10L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(projetDetailleRepository, never()).save(any());
    }
}
