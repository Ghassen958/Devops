package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.repository.EntrepriseRepository;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EntrepriseServiceImplTest {

    @Mock
    private EntrepriseRepository entrepriseRepository;

    @InjectMocks
    private EntrepriseServiceImpl entrepriseService;

    @Test
    void addEntrepriseShouldSaveAndReturnEntity() {
        Entreprise input = Entreprise.builder().nom("Esprit").adresse("Ariana").build();
        Entreprise saved = Entreprise.builder().id(1L).nom("Esprit").adresse("Ariana").build();
        when(entrepriseRepository.save(input)).thenReturn(saved);

        Entreprise result = entrepriseService.addEntreprise(input);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Esprit", result.getNom());
        verify(entrepriseRepository).save(input);
    }

    @Test
    void updateEntrepriseShouldSaveAndReturnEntity() {
        Entreprise input = Entreprise.builder().id(1L).nom("Esprit Tech").adresse("Tunis").build();
        when(entrepriseRepository.save(input)).thenReturn(input);

        Entreprise result = entrepriseService.updateEntreprise(input);

        assertEquals("Esprit Tech", result.getNom());
        verify(entrepriseRepository).save(input);
    }

    @Test
    void deleteEntrepriseShouldInvokeDeleteById() {
        entrepriseService.deleteEntreprise(1L);

        verify(entrepriseRepository).deleteById(1L);
    }

    @Test
    void getEntrepriseByIdShouldReturnEntityWhenFoundAndNullWhenMissing() {
        Entreprise entreprise = Entreprise.builder().id(1L).nom("Esprit").build();
        when(entrepriseRepository.findById(1L)).thenReturn(Optional.of(entreprise));
        when(entrepriseRepository.findById(99L)).thenReturn(Optional.empty());

        assertEquals(entreprise, entrepriseService.getEntrepriseById(1L));
        assertNull(entrepriseService.getEntrepriseById(99L));
    }

    @Test
    void getAllEntreprisesShouldReturnListAndHandleEmptyList() {
        Entreprise entreprise = Entreprise.builder().id(1L).nom("Esprit").build();
        when(entrepriseRepository.findAll()).thenReturn(List.of(entreprise));
        assertEquals(1, entrepriseService.getAllEntreprises().size());

        when(entrepriseRepository.findAll()).thenReturn(Collections.emptyList());
        assertTrue(entrepriseService.getAllEntreprises().isEmpty());
    }
}
